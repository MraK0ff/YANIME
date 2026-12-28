package su.afk.yummy.tv.feature.playersetup.ui.mobile.utils.yanime

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import su.afk.yummy.tv.core.model.settings.AppInterfaceLanguage
import su.afk.yummy.tv.core.model.settings.AppTheme
import su.afk.yummy.tv.core.model.settings.BackgroundStyle
import su.afk.yummy.tv.feature.playersetup.resources.Res
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_background_amoled
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_background_dark
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_background_light
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_background_system
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_language_english
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_language_russian
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_language_ukrainian
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_theme_amber
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_theme_dynamic
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_theme_forest
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_theme_gold
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_theme_graphite
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_theme_lavender
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_theme_mint
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_theme_ocean
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_theme_ruby
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_theme_sakura
import su.afk.yummy.tv.feature.playersetup.resources.player_setup_theme_sunset

@Composable
internal fun AppInterfaceLanguage.setupLabel(): String = stringResource(when (this) {
    AppInterfaceLanguage.RUSSIAN -> Res.string.player_setup_language_russian
    AppInterfaceLanguage.ENGLISH -> Res.string.player_setup_language_english
    AppInterfaceLanguage.UKRAINIAN -> Res.string.player_setup_language_ukrainian
})

@Composable
internal fun AppTheme.setupLabel(): String = stringResource(when (this) {
    AppTheme.GRAPHITE -> Res.string.player_setup_theme_graphite
    AppTheme.WARM_AMBER -> Res.string.player_setup_theme_amber
    AppTheme.SAKURA -> Res.string.player_setup_theme_sakura
    AppTheme.MINT -> Res.string.player_setup_theme_mint
    AppTheme.OCEAN -> Res.string.player_setup_theme_ocean
    AppTheme.LAVENDER -> Res.string.player_setup_theme_lavender
    AppTheme.RUBY -> Res.string.player_setup_theme_ruby
    AppTheme.FOREST -> Res.string.player_setup_theme_forest
    AppTheme.SUNSET -> Res.string.player_setup_theme_sunset
    AppTheme.GOLD -> Res.string.player_setup_theme_gold
    AppTheme.DYNAMIC -> Res.string.player_setup_theme_dynamic
})

@Composable
internal fun BackgroundStyle.setupLabel(): String = stringResource(when (this) {
    BackgroundStyle.SYSTEM -> Res.string.player_setup_background_system
    BackgroundStyle.LIGHT -> Res.string.player_setup_background_light
    BackgroundStyle.DARK -> Res.string.player_setup_background_dark
    BackgroundStyle.AMOLED -> Res.string.player_setup_background_amoled
})
