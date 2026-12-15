package su.afk.yummy.tv.android.seasonal

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.LifecycleOwner
import dagger.hilt.android.qualifiers.ApplicationContext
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
import su.afk.yummy.tv.core.utils.coroutines.di.DefaultApplicationScope
import su.afk.yummy.tv.core.utils.system.ProcessLifecycleCoordinator
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Единственная точка управления launcher aliases. Сезонный баннер имеет приоритет над
 * тематическим; вне праздничного периода используется тема приложения. Переключение выполняется
 * при уходе процесса в фон, чтобы не отключить entry point текущей задачи.
 *
 * Некоторые TV Launcher кешируют баннеры и могут обновить их не сразу после смены компонента.
 */
@Singleton
class SeasonalAppIconSwitcher @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val settingsStore: SettingsStore,
    private val appClock: AppClock,
    @DefaultApplicationScope private val scope: CoroutineScope,
) : ProcessLifecycleCoordinator() {

    private data class Selection(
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

    private fun apply(selection: Selection) {
        val targetAlias = when (selection.seasonalTheme) {
            SeasonalTheme.HALLOWEEN -> HALLOWEEN_ALIAS
            SeasonalTheme.CHRISTMAS -> CHRISTMAS_ALIAS
            SeasonalTheme.NEW_YEAR -> NEW_YEAR_ALIAS
            SeasonalTheme.NONE -> selection.appTheme.toLauncherAlias()
        }
        val packageManager = context.packageManager
        val target = component(targetAlias)

        // Сначала включаем новую точку входа. Так при смене alias приложение не остаётся
        // без активного launcher-компонента даже на короткое время.
        if (!isEnabled(packageManager, targetAlias)) {
            packageManager.setComponentEnabledSetting(
                target,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
        }

        allAliases.forEach { alias ->
            if (alias == targetAlias || !isEnabled(packageManager, alias)) return@forEach
            packageManager.setComponentEnabledSetting(
                component(alias),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
    }

    private fun isEnabled(packageManager: PackageManager, alias: String): Boolean {
        return when (packageManager.getComponentEnabledSetting(component(alias))) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> alias == DEFAULT_ALIAS
            else -> false
        }
    }

    private fun component(alias: String) = ComponentName(context, alias)

    // Имена классов alias'ов раскрываются манифестом от namespace (su.afk.yummy.tv), а не от
    // applicationId: package в ComponentName берётся из context.packageName, класс — этот.
    private fun alias(simpleName: String) = "su.afk.yummy.tv.android.launcher.$simpleName"

    private val DEFAULT_ALIAS get() = alias("DefaultLauncherAlias")
    private val WARM_AMBER_ALIAS get() = alias("WarmAmberLauncherAlias")
    private val SAKURA_ALIAS get() = alias("SakuraLauncherAlias")
    private val MINT_ALIAS get() = alias("MintLauncherAlias")
    private val OCEAN_ALIAS get() = alias("OceanLauncherAlias")
    private val LAVENDER_ALIAS get() = alias("LavenderLauncherAlias")
    private val RUBY_ALIAS get() = alias("RubyLauncherAlias")
    private val FOREST_ALIAS get() = alias("ForestLauncherAlias")
    private val SUNSET_ALIAS get() = alias("SunsetLauncherAlias")
    private val GOLD_ALIAS get() = alias("GoldLauncherAlias")
    private val HALLOWEEN_ALIAS get() = alias("HalloweenLauncherAlias")
    private val CHRISTMAS_ALIAS get() = alias("ChristmasLauncherAlias")
    private val NEW_YEAR_ALIAS get() = alias("NewYearLauncherAlias")

    private val allAliases by lazy {
        listOf(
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
            CHRISTMAS_ALIAS,
            NEW_YEAR_ALIAS,
        )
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

}
