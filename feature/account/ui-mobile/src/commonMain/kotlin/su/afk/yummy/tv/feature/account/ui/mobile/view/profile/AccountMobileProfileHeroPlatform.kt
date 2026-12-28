package su.afk.yummy.tv.feature.account.ui.mobile.view.profile

import androidx.compose.runtime.Composable

internal expect fun isWideBannerAvifSupported(): Boolean

/** Центрировать кнопки шапки, когда сверху сбоку есть вырез и экран вертикальный. */
@Composable
internal expect fun isProfileHeroTopActionsCentered(): Boolean
