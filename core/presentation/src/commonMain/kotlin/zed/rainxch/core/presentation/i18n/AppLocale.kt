package zed.rainxch.core.presentation.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf

/**
 * Holds the user-selected locale as a BCP 47 tag (e.g., "zh-CN", "en", "ja").
 * When null, falls back to system default.
 */
var _customAppLocaleState: MutableState<String?> = mutableStateOf(null)

/** Convenience getter/setter for external code */
var customAppLocale: String?
    get() = _customAppLocaleState.value
    set(value) { _customAppLocaleState.value = value }

/**
 * Platform-specific locale management.
 * Each platform implements this to correctly propagate locale changes.
 */
expect object LocalAppLocale {
    @Composable fun current(): String
    @Composable infix fun provides(value: String?): LocaleProviderResult
}

/**
 * Result of providing a locale. Contains all necessary tokens to apply providers.
 */
data class LocaleProviderResult(
    val appLocaleProvider: androidx.compose.runtime.ProvidedValue<*>,
    val composeEnvProvider: androidx.compose.runtime.ProvidedValue<*>? = null,
)

/**
 * Wraps application content with locale-aware environment.
 *
 * **v5 Critical Fix — Runtime Locale Switching**:
 *
 * The root cause of language switching not working is that Compose Resources uses an
 * internal `LocalComposeEnvironment` (a `staticCompositionLocalOf`) which caches its value.
 * Simply calling `Locale.setDefault()` is NOT enough because:
 *
 * 1. `staticCompositionLocalOf { getSystemEnvironment() }` computes once → caches forever
 * 2. `stringResource()` reads from this cache → always gets initial (English) environment
 * 3. Even with `key()` + full recomposition, the cached value never changes ❌
 *
 * **Solution**: Override `LocalComposeEnvironment` via reflection with a custom
 * `ComposeEnvironment` that returns the correct `ResourceEnvironment(language, region)`.
 */
@Composable
fun AppEnvironment(content: @Composable () -> Unit) {
    val locale by _customAppLocaleState

    val result = LocalAppLocale provides locale

    // Apply our custom locale + the critical LocalComposeEnvironment override
    if (result.composeEnvProvider != null) {
        androidx.compose.runtime.CompositionLocalProvider(
            result.appLocaleProvider,
            result.composeEnvProvider,
        ) {
            key(locale) {
                content()
            }
        }
    } else {
        androidx.compose.runtime.CompositionLocalProvider(result.appLocaleProvider) {
            key(locale) {
                content()
            }
        }
    }
}
