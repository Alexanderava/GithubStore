package zed.rainxch.githubstore

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.mp.KoinPlatform
import zed.rainxch.core.domain.repository.TweaksRepository
import zed.rainxch.core.presentation.i18n.customAppLocale
import zed.rainxch.githubstore.DesktopDeepLink
import zed.rainxch.githubstore.app.desktop.KeyboardNavigation
import zed.rainxch.githubstore.app.desktop.KeyboardNavigationEvent
import zed.rainxch.githubstore.app.di.initKoin
import zed.rainxch.githubstore.core.presentation.res.Res
import zed.rainxch.githubstore.core.presentation.res.app_icon
import zed.rainxch.githubstore.core.presentation.res.app_name
import java.awt.Desktop
import java.util.Locale
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    // Reduce JVM DNS cache TTL so network changes (VPN on/off) are picked up quickly.
    java.security.Security.setProperty("networkaddress.cache.ttl", "30")
    java.security.Security.setProperty("networkaddress.cache.negative.ttl", "5")

    initKoin()

    // Apply saved language preference BEFORE Compose starts rendering.
    // This ensures stringResource() resolves to the correct translation on cold-start.
    // Runtime locale changes are handled by AppEnvironment + key() in Main.kt.
    runBlocking {
        val tweaksRepository: TweaksRepository = KoinPlatform.getKoin().get<TweaksRepository>()
        val language = tweaksRepository.getAppLanguage().first()
        val tag = language.languageTag ?: return@runBlocking

        // Set global locale variable for AppEnvironment to pick up
        customAppLocale = tag

        // Set JVM default Locale for date/number formatters
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(Locale.Category.DISPLAY, locale)
        Locale.setDefault(Locale.Category.FORMAT, locale)

        // CRITICAL: Set System properties for Compose Resources string matching!
        // Compose Resources uses LanguageQualifier/RegionQualifier which reads from:
        //   System.getProperty("user.language") → e.g. "zh"
        //   System.getProperty("user.country")  → e.g. "CN"
        // Without these, stringResource() ALWAYS falls back to English (default).
        System.setProperty("user.language", locale.language)
        if (!locale.country.isNullOrEmpty()) {
            System.setProperty("user.country", locale.country)
        }
    }

    val deepLinkArg = args.firstOrNull()

    if (deepLinkArg != null && DesktopDeepLink.tryForwardToRunningInstance(deepLinkArg)) {
        exitProcess(0)
    }

    DesktopDeepLink.registerUriSchemeIfNeeded()

    application {
        var deepLinkUri by mutableStateOf(deepLinkArg)

        LaunchedEffect(Unit) {
            DesktopDeepLink.startInstanceListener { uri ->
                deepLinkUri = uri
            }
        }

        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().let { desktop ->
                if (desktop.isSupported(Desktop.Action.APP_OPEN_URI)) {
                    desktop.setOpenURIHandler { event ->
                        deepLinkUri = event.uri.toString()
                    }
                }
            }
        }

        Window(
            onCloseRequest = ::exitApplication,
            title = stringResource(Res.string.app_name),
            icon = painterResource(Res.drawable.app_icon),
            onKeyEvent = { keyEvent ->
                if (keyEvent.key == Key.F && keyEvent.type == KeyEventType.KeyDown) {
                    if (keyEvent.isCtrlPressed || keyEvent.isMetaPressed) {
                        KeyboardNavigation.onKeyClicked(KeyboardNavigationEvent.OnCtrlFClick)
                        true
                    } else {
                        false
                    }
                } else {
                    false
                }
            },
        ) {
            App(deepLinkUri = deepLinkUri)
        }
    }
}
