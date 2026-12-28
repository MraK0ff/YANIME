package su.afk.yummy.tv.android.seasonal

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import su.afk.yummy.tv.core.common.coroutines.AppClock
import su.afk.yummy.tv.core.common.coroutines.runSuspendCatching
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme
import su.afk.yummy.tv.core.model.seasonal.seasonalThemeAt
import su.afk.yummy.tv.core.model.settings.AppTheme
import su.afk.yummy.tv.core.preferences.settings.SettingsStore
import su.afk.yummy.tv.core.utils.system.ProcessLifecycleCoordinator

/**
 * Единственная точка управления launcher aliases. Сезонный баннер имеет приоритет над
 * тематическим; вне праздничного периода используется тема приложения. Переключение выполняется
 * при уходе процесса в фон, чтобы не отключить entry point текущей задачи.
 *
 * Некоторые TV Launcher кешируют баннеры и могут обновить их не сразу после смены компонента.
 */

class SeasonalAppIconSwitcher(
    private val context: Context,
    private val settingsStore: SettingsStore,
    private val appClock: AppClock,
    private val scope: CoroutineScope,
    private val getComponentState: (String) -> Int = { aliasName ->
        context.packageManager.getComponentEnabledSetting(ComponentName(context, aliasName))
    },
    private val setComponentState: (String, Int) -> Unit = { aliasName, state ->
        context.packageManager.setComponentEnabledSetting(
            ComponentName(context, aliasName),
            state,
            PackageManager.DONT_KILL_APP,
        )
    },
) : ProcessLifecycleCoordinator() {

    internal data class Selection(
        val seasonalTheme: SeasonalTheme,
        val appTheme: AppTheme,
    )

    @Volatile
    private var desiredSelection: Selection? = null

    override fun start() {
        super.start()
        scope.launch {
            runSuspendCatching {
                settingsStore.mainSettingsSnapshot
                    .map { snapshot ->
                        Selection(
                            seasonalTheme = if (snapshot.seasonalDecorationsEnabled) {
                                snapshot.seasonalThemeOverride ?: seasonalThemeAt(appClock.nowMillis())
                            } else {
                                SeasonalTheme.NONE
                            },
                            appTheme = snapshot.appTheme,
                        )
                    }
                    .distinctUntilChanged()
                    .collect { desiredSelection = it }
            }
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        desiredSelection?.let(::apply)
    }

    /** Тестовый/ручной вход: сезонная тема поверх стандартной (graphite) темы приложения. */
    internal fun apply(theme: SeasonalTheme) = apply(Selection(theme, AppTheme.GRAPHITE))

    internal fun apply(selection: Selection) {
        val targetAlias = when (selection.seasonalTheme) {
            SeasonalTheme.HALLOWEEN -> HALLOWEEN_ALIAS
            SeasonalTheme.NEW_YEAR -> NEW_YEAR_ALIAS
            // Отдельной рождественской иконки нет — используем тему приложения.
            SeasonalTheme.NONE, SeasonalTheme.CHRISTMAS -> selection.appTheme.toLauncherAlias()
        }

        // Сначала включаем новую точку входа. Так при смене alias приложение не остаётся
        // без активного launcher-компонента даже на короткое время.
        if (!isEnabled(targetAlias)) {
            setComponentState(targetAlias, PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
        }

        ALL_ALIASES.forEach { alias ->
            if (alias == targetAlias || !isEnabled(alias)) return@forEach
            setComponentState(alias, PackageManager.COMPONENT_ENABLED_STATE_DISABLED)
        }
    }

    private fun isEnabled(alias: String): Boolean {
        return when (getComponentState(alias)) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> alias == DEFAULT_ALIAS
            else -> false
        }
    }

    private fun AppTheme.toLauncherAlias(): String = when (this) {
        AppTheme.WARM_AMBER, AppTheme.DYNAMIC -> WARM_AMBER_ALIAS
        AppTheme.SAKURA -> SAKURA_ALIAS
        AppTheme.MINT -> MINT_ALIAS
        AppTheme.OCEAN -> OCEAN_ALIAS
        AppTheme.GRAPHITE -> DEFAULT_ALIAS
        AppTheme.LAVENDER -> LAVENDER_ALIAS
        AppTheme.RUBY -> RUBY_ALIAS
        AppTheme.FOREST -> FOREST_ALIAS
        AppTheme.SUNSET -> SUNSET_ALIAS
        AppTheme.GOLD -> GOLD_ALIAS
    }

    private companion object {
        const val PACKAGE = "su.afk.yummy.tv.android.launcher"

        const val DEFAULT_ALIAS = "$PACKAGE.DefaultLauncherAlias"
        const val WARM_AMBER_ALIAS = "$PACKAGE.WarmAmberLauncherAlias"
        const val SAKURA_ALIAS = "$PACKAGE.SakuraLauncherAlias"
        const val MINT_ALIAS = "$PACKAGE.MintLauncherAlias"
        const val OCEAN_ALIAS = "$PACKAGE.OceanLauncherAlias"
        const val LAVENDER_ALIAS = "$PACKAGE.LavenderLauncherAlias"
        const val RUBY_ALIAS = "$PACKAGE.RubyLauncherAlias"
        const val FOREST_ALIAS = "$PACKAGE.ForestLauncherAlias"
        const val SUNSET_ALIAS = "$PACKAGE.SunsetLauncherAlias"
        const val GOLD_ALIAS = "$PACKAGE.GoldLauncherAlias"
        const val HALLOWEEN_ALIAS = "$PACKAGE.HalloweenLauncherAlias"
        const val NEW_YEAR_ALIAS = "$PACKAGE.NewYearLauncherAlias"

        val ALL_ALIASES = listOf(
            DEFAULT_ALIAS,
            WARM_AMBER_ALIAS,
            SAKURA_ALIAS,
            MINT_ALIAS,
            OCEAN_ALIAS,
            LAVENDER_ALIAS,
            RUBY_ALIAS,
            FOREST_ALIAS,
            SUNSET_ALIAS,
            GOLD_ALIAS,
            HALLOWEEN_ALIAS,
            NEW_YEAR_ALIAS,
        )
    }
}
