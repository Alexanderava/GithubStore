package zed.rainxch.core.presentation.i18n

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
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
     * Updates both [Locale.setDefault] and Android's [Configuration] so that
     * stringResource() and all system-level formatters resolve correctly.
     */
    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        if (default == null) {
            default = Locale.getDefault()
        }

        val configuration = LocalConfiguration.current

        val new = when (value) {
            null -> default!!
            else -> Locale.forLanguageTag(value)
        }

        // Update JVM default for date/number formatting
        Locale.setDefault(new)

        // Update Android Configuration for resource resolution
        configuration.setLocale(new)

        // Force Android resources to reload with new config
        val resources = LocalContext.current.resources
        resources.updateConfiguration(configuration, resources.displayMetrics)

        return LocalAppLocaleInternal.provides(new.toString())
    }
}
