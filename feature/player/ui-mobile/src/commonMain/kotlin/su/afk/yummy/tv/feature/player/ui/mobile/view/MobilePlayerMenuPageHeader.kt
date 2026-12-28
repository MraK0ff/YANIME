package su.afk.yummy.tv.feature.player.ui.mobile.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Заголовок страницы теперь находится в общей шапке шторки:
 * там он выравнивается слева, а кнопка сворачивания остаётся по центру.
 * Сохраняем совместимую сигнатуру для существующих страниц.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun MobilePlayerMenuPageHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
) = Unit
