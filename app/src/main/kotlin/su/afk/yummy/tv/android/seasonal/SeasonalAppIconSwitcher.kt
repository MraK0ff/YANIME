package su.afk.yummy.tv.android.seasonal

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.LifecycleOwner
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import su.afk.yummy.tv.core.common.coroutines.AppClock
import su.afk.yummy.tv.core.common.coroutines.runSuspendCatching
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme
import su.afk.yummy.tv.core.model.seasonal.seasonalThemeAt
import su.afk.yummy.tv.core.model.settings.AppTheme
import su.afk.yummy.tv.core.preferences.settings.SettingsStore
import su.afk.yummy.tv.core.utils.coroutines.di.DefaultApplicationScope
import su.afk.yummy.tv.core.utils.system.ProcessLifecycleCoordinator
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Единственный координатор launcher-оформления: выбирает сезонный alias, если сезонное
 * оформление активно, иначе — alias текущей темы приложения. Применяет изменения при уходе
 * процесса в фон, чтобы не отключить alias, через который запущена текущая задача.
 *
 * Android Launcher может кешировать баннеры; переключение alias обновляет package component,
 * но не гарантирует мгновенное обновление изображения на каждом OEM-лаунчере.
 */
@Singleton
class SeasonalAppIconSwitcher @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val settingsStore: SettingsStore,
    private val appClock: AppClock,
    @DefaultApplicationScope private val scope: CoroutineScope,
) : ProcessLifecycleCoordinator() {

    private data class LauncherSelection(
        val seasonalTheme: SeasonalTheme,
        val appTheme: AppTheme,
    )

    @Volatile
    private var desiredSelection: LauncherSelection? = null

    override fun start() {
        super.start()
        scope.launch {
            runSuspendCatching {
                combine(
                    settingsStore.seasonalDecorationsEnabled,
                    settingsStore.appTheme,
                ) { seasonalEnabled, appTheme ->
                    LauncherSelection(
                        seasonalTheme = if (seasonalEnabled) {
                            seasonalThemeAt(appClock.nowMillis())
                        } else {
                            SeasonalTheme.NONE
                        },
                        appTheme = appTheme,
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

    private fun apply(selection: LauncherSelection) {
        val targetAlias = when (selection.seasonalTheme) {
            SeasonalTheme.HALLOWEEN -> HALLOWEEN_ALIAS
            SeasonalTheme.NEW_YEAR -> NEW_YEAR_ALIAS
            SeasonalTheme.NONE -> selection.appTheme.toLauncherAlias()
        }

        val packageManager = context.packageManager
        val target = component(targetAlias)

        // Сначала включаем новый entry point, чтобы приложение никогда не оставалось
        // без доступного launcher alias. После этого отключаем все остальные aliases.
        if (!isEffectivelyEnabled(packageManager, targetAlias)) {
            packageManager.setComponentEnabledSetting(
                target,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
        }

        ALL_ALIASES.forEach { alias ->
            if (alias == targetAlias) return@forEach
            val component = component(alias)
            if (isEffectivelyEnabled(packageManager, alias)) {
                packageManager.setComponentEnabledSetting(
                    component,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
    }

    private fun isEffectivelyEnabled(
        packageManager: PackageManager,
        alias: String,
    ): Boolean = when (packageManager.getComponentEnabledSetting(component(alias))) {
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
        PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
        PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> alias == DEFAULT_ALIAS
        else -> false
    }

    private fun component(alias: String) = ComponentName(context, alias)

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
