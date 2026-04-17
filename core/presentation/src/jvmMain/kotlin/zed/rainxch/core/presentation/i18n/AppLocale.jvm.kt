package zed.rainxch.core.presentation.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

actual object LocalAppLocale {
    private var default: Locale? = null

    private val LocalAppLocaleInternal = staticCompositionLocalOf {
        Locale.getDefault().toString()
    }

    @Composable
    actual fun current(): String {
        return LocalAppLocaleInternal.current
    }

    /**
     * Provides a new locale to the Composition.
     *
     * **v5 Critical Fix — Runtime Locale Switching:**
     *
     * ### Root Cause
     * Compose Resources uses TWO internal classes:
     * - `LocalComposeEnvironment`: `staticCompositionLocalOf { getSystemEnvironment() }` — caches forever ❌
     * - `ComposeEnvironment`: interface with `rememberEnvironment()` method — internal ❌
     *
     * Both are marked `internal` in the compose-resources library.
     * Simply calling `Locale.setDefault()` does NOT update the cached environment,
     * so `stringResource()` ALWAYS returns English strings regardless of locale changes.
     *
     * ### Solution: Pure Reflection Override ✅
     * Since all relevant types are `internal`, we use Java reflection to:
     * 1. Access `getLocalComposeEnvironment()` — public getter returning internal type
     * 2. Create a `ResourceEnvironment(language, region, theme, density)` — public constructor
     * 3. Create an anonymous `ComposeEnvironment` instance via `Proxy` — bypasses internal
     * 4. Override `LocalComposeEnvironment` via `CompositionLocalProvider`
     */
    @Composable
    actual infix fun provides(value: String?): LocaleProviderResult {
        if (default == null) {
            default = Locale.getDefault()
        }

        val new = when (value) {
            null -> default!!
            else -> Locale.forLanguageTag(value)
        }

        // Set JVM default Locale for date/number formatters
        Locale.setDefault(Locale.Category.DISPLAY, new)
        Locale.setDefault(Locale.Category.FORMAT, new)

        // Set System properties for any legacy code
        System.setProperty("user.language", new.language)
        if (!new.country.isNullOrEmpty()) {
            System.setProperty("user.country", new.country)
        }

        // ★★★ THE KEY FIX ★★★
        // Use reflection to override the internal LocalComposeEnvironment
        val composeEnvProvider = overrideLocalComposeEnvironment(new.language, new.country)

        // Our own locale tracking
        val appLocaleProvider = LocalAppLocaleInternal.provides(new.toString())

        return LocaleProviderResult(
            appLocaleProvider = appLocaleProvider,
            composeEnvProvider = composeEnvProvider,
        )
    }
}

/**
 * Uses pure reflection to override the internal `LocalComposeEnvironment`.
 *
 * Why reflection? Because these are ALL internal in org.jetbrains.compose.resources:
 * - `LocalComposeEnvironment` field (ProvidableCompositionLocal<ComposeEnvironment>)
 * - `ComposeEnvironment` interface
 * - `LocalComposeEnvironment.getter` returns the internal type
 *
 * But Kotlin's `internal` is just JVM package-private, so we can bypass it.
 */
@Suppress("UNCHECKED_CAST")
@Composable
private fun overrideLocalComposeEnvironment(language: String, country: String): ProvidedValue<*>? {
    try {
        val resourceEnvKtClass = Class.forName("org.jetbrains.compose.resources.ResourceEnvironmentKt")

        // 1. Get LocalComposeEnvironment via public getter
        val getMethod = resourceEnvKtClass.getDeclaredMethod("getLocalComposeEnvironment")
        getMethod.isAccessible = true
        val localEnv = getMethod.invoke(null) // ProvidableCompositionLocal<ComposeEnvironment>

        // 2. Create ResourceEnvironment (PUBLIC class, 4 args: lang, region, theme, density)
        val resEnvClassName = "org.jetbrains.compose.resources.ResourceEnvironment"
        val langQualClassName = "org.jetbrains.compose.resources.LanguageQualifier"
        val regionQualClassName = "org.jetbrains.compose.resources.RegionQualifier"
        val themeQualClassName = "org.jetbrains.compose.resources.ThemeQualifier"
        val densQualClassName = "org.jetbrains.compose.resources.DensityQualifier"

        val langQualifierCtor = Class.forName(langQualClassName).getConstructor(String::class.java)
        val regionQualifierCtor = Class.forName(regionQualClassName).getConstructor(String::class.java)
        // ThemeQualifier: use companion's selectByValue(Boolean) → null means system default
        val themeCompanion = Class.forName(themeQualClassName).getField("Companion").get(null)
        val themeSelectMethod = themeCompanion.javaClass.methods.find { it.name == "selectByValue" }
        val themeQualifier = themeSelectMethod?.invoke(themeCompanion, false) ?: null
        // DensityQualifier: use companion's selectByValue(Int) → 0 means system default  
        val densCompanion = Class.forName(densQualClassName).getField("Companion").get(null)
        val densSelectMethod = densCompanion.javaClass.methods.find { it.name == "selectByValue" }
        val densityQualifier = densSelectMethod?.invoke(densCompanion, 0) ?: null

        val langQ = langQualifierCtor.newInstance(language)
        val regionQ = regionQualifierCtor.newInstance(country.ifEmpty { "" })
        val resEnvCtor = Class.forName(resEnvClassName).getConstructors().first()
        val resourceEnv = resEnvCtor.newInstance(langQ, regionQ, themeQualifier, densityQualifier)

        // 3. Create a Proxy implementing the internal ComposeEnvironment interface
        // The interface has one method: ResourceEnvironment rememberEnvironment(Composer, Int)
        val composeEnvInterface = Class.forName("org.jetbrains.compose.resources.ComposeEnvironment")
        val composeEnvProxy = java.lang.reflect.Proxy.newProxyInstance(
            composeEnvInterface.classLoader,
            arrayOf(composeEnvInterface),
        ) { proxy, method, args ->
            when (method.name) {
                "rememberEnvironment" -> resourceEnv
                "equals" -> proxy === args?.get(0)
                "hashCode" -> System.identityHashCode(proxy)
                "toString" -> "CustomComposeEnvironment(language=$language, region=$country)"
                else -> null
            }
        }

        // 4. Create ProvidedValue using the 'provides' extension function
        // This is equivalent to: localEnv provides composeEnvProxy
        val provableLocalClass = localEnv.javaClass.superclass  // ProvidableCompositionLocal<T>
        val providesFunc = provableLocalClass.declaredMethods.find {
            it.name == "provides" && it.parameterCount == 1
        }
        if (providesFunc != null) {
            providesFunc.isAccessible = true
            return providesFunc.invoke(localEnv, composeEnvProxy) as ProvidedValue<*>
        }

        return null
    } catch (e: Exception) {
        println("⚠️ Could not override LocalComposeEnvironment: ${e.message}")
        e.printStackTrace()
        return null
    }
}
