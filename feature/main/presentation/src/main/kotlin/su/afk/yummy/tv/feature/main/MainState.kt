package su.afk.yummy.tv.feature.main

import su.afk.yummy.tv.core.model.anime.CardListStatus
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme
import su.afk.yummy.tv.core.model.settings.AppTheme
import su.afk.yummy.tv.core.model.settings.BackgroundStyle
import su.afk.yummy.tv.core.model.settings.NavTransitionStyle
import su.afk.yummy.tv.core.model.settings.MobileHeaderScrollStyle
import su.afk.yummy.tv.core.model.settings.MobileNavigationBarStyle
import su.afk.yummy.tv.core.model.settings.MobileTabSwitchStyle
import su.afk.yummy.tv.core.model.settings.PosterCardSize
import su.afk.yummy.tv.core.mvi.UiEffect
import su.afk.yummy.tv.core.mvi.UiEvent
import su.afk.yummy.tv.core.mvi.UiState
import su.afk.yummy.tv.core.navigation.root.RootTab
import su.afk.yummy.tv.core.preferences.settings.AppearanceSettingsStore

class MainState {

    data class State(
        /** Не показываем интерфейс до получения сохранённой темы и фона из DataStore. */
        val appearanceLoaded: Boolean = false,
        val appTheme: AppTheme = AppTheme.GRAPHITE,
        val backgroundStyle: BackgroundStyle = BackgroundStyle.AMOLED,
        val navTransitionStyle: NavTransitionStyle = NavTransitionStyle.FADE_SCALE,
        val mobileNavigationBarStyle: MobileNavigationBarStyle = MobileNavigationBarStyle.FLOATING,
        val mobileTabSwitchStyle: MobileTabSwitchStyle = MobileTabSwitchStyle.EXPAND,
        val mobileHeaderScrollStyle: MobileHeaderScrollStyle = MobileHeaderScrollStyle.SLIDE_FADE,
        val mobileHeaderEnabled: Boolean = true,
        val mobileSearchFabEnabled: Boolean = false,
        val mobileClassicBottomBar: Boolean = false,
        val seasonalDecorationsEnabled: Boolean = true,
        val seasonalThemeOverride: SeasonalTheme? = null,
        /** Праздничная тема, включившаяся автоматически, о которой пользователю ещё не сообщили. */
        val seasonalPrompt: SeasonalTheme? = null,
        /** Тур по главным вкладкам ещё не пройден и приветственные слайды уже закрыты. */
        val showMainOnboardingTour: Boolean = false,
        val posterCardSize: PosterCardSize = PosterCardSize.STANDARD,
        val yaniNickname: String = "",
        val yaniAvatarUrl: String = "",
        val isYaniSignedIn: Boolean = false,
        val isYaniAuthResolved: Boolean = false,
        val unreadNotificationsCount: Int = 0,
        val isOnline: Boolean = true,
        /** UI hint that requests are currently served from the static Yani mirror. */
        val isYaniMirrorActive: Boolean = false,
        /** Есть ли локальные/активные загрузки для отдельной вкладки. */
        val hasVideoDownloads: Boolean = false,
        val mobileMainTabsOrder: List<String> = AppearanceSettingsStore.defaultMobileMainTabsOrder,
        val mobileMainTabsEnabled: Set<String> = AppearanceSettingsStore.defaultMobileMainTabsEnabled,
        /** Списки пользователя по animeId — для подписи карточек тайтлов. */
        val libraryListStatuses: Map<Int, CardListStatus> = emptyMap(),
        /** Избранные тайтлы; не зависит от статуса пользовательского списка. */
        val libraryFavoriteAnimeIds: Set<Int> = emptySet(),
        /** Оценки пользователя по animeId — чтобы в чужих списках показывать и свою. */
        val libraryUserRatings: Map<Int, Int> = emptyMap(),
    ) : UiState

    /** Пользовательские действия в корневом контейнере приложения. */
    sealed class Event : UiEvent {
        /**
         * Корневая вкладка выбрана в меню (боковое на TV, бар или рейка на мобильном).
         * [popToRootOnReselect] — сбросить стек вкладки при повторном выборе текущей.
         */
        data class RootSelected(val root: RootTab, val popToRootOnReselect: Boolean) : Event()

        /** Пользователь ответил на диалог о праздничном оформлении; [disable] — отключить его. */
        data class SeasonalPromptAnswered(val disable: Boolean) : Event()

        /** Тур по главным вкладкам завершён или пропущен. */
        data object OnboardingMainTourFinished : Event()
    }

    sealed class Effect : UiEffect {
        /** Глобальный тост поверх экранов. Эффект, а не state: не всплывает повторно. */
        data class ShowToast(val message: String) : Effect()
    }
}
