package su.afk.yummy.tv.core.designsystem.seasonal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import coil3.gif.repeatCount
import coil3.request.ImageRequest
import su.afk.yummy.tv.core.model.anime.utils.StaticAssetMirrorConfig
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme

/** Анимированный WebP декора (шляпа, росчерк, хвост) со статического зеркала (`static/`). */
private const val HalloweenAvatarDecorFile = "halloween-avatar-decor.webp"

/** Анимированный WebP декора (морозное кольцо с блёстками) со статического зеркала (`static/`). */
private const val NewYearAvatarDecorFile = "new-year-avatar-decor.webp"

/** Во сколько раз квадрат декора больше аватарки: аватарка занимает 240 из 288 px кадра. */
private const val AvatarDecorScale = 1.2f

private fun SeasonalTheme.avatarDecorFile(): String? = when (this) {
    SeasonalTheme.HALLOWEEN -> HalloweenAvatarDecorFile
    SeasonalTheme.CHRISTMAS, SeasonalTheme.NEW_YEAR -> NewYearAvatarDecorFile
    SeasonalTheme.NONE -> null
}

/**
 * Область аватарки с сезонным декором. В праздничных темах (Хэллоуин, Новый год) это квадрат, в который целиком
 * вписан анимированный декор, а круглая аватарка из [content] лежит внутри и сохраняет размер [avatarSize]. Если
 * S3-зеркало не настроено или тема обычная — рендерится только квадрат [avatarSize]. [content] сам скругляет аватарку.
 */
@Composable
fun SeasonalAvatarFrame(
    avatarSize: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val theme = rememberSeasonalTheme()
    val decorFile = theme.avatarDecorFile()
    val decorUrls = remember(decorFile) {
        decorFile?.let(StaticAssetMirrorConfig::candidateUrls).orEmpty()
    }
    if (decorFile == null || decorUrls.isEmpty()) {
        Box(
            modifier = modifier.size(if (theme == SeasonalTheme.NEW_YEAR) avatarSize * AvatarDecorScale else avatarSize),
            contentAlignment = Alignment.Center,
        ) {
            content()
            if (theme == SeasonalTheme.NEW_YEAR) {
                Canvas(Modifier.fillMaxSize()) {
                    val hatSize = minOf(size.width, size.height) * 0.42f
                    translate(left = size.width * 0.50f, top = size.height * 0.13f) {
                        drawSantaHat(hatSize)
                    }
                }
            }
        }
        return
    }
    val animated = rememberSeasonalOverlayEnabled()
    var urlIndex by remember(decorUrls) { mutableIntStateOf(0) }
    val decorUrl = decorUrls.getOrNull(urlIndex)
    val cacheKey = "seasonal-avatar-decor:$decorFile"
    val request = ImageRequest.Builder(LocalContext.current)
        .data(decorUrl)
        .memoryCacheKey(cacheKey)
        .diskCacheKey(cacheKey)
        // Без анимаций проигрываем один раз и замираем на последнем кадре.
        .apply { if (!animated) repeatCount(0) }
        .build()
    Box(
        modifier = modifier.size(avatarSize * AvatarDecorScale),
        contentAlignment = Alignment.Center,
    ) {
        content()
        if (decorUrl != null) {
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
                onError = {
                    if (urlIndex + 1 < decorUrls.size) urlIndex++
                },
            )
        }
        // Колпак показывается только 31 декабря и 1 января и заметно выступает над аватаркой.
        if (theme == SeasonalTheme.NEW_YEAR) {
            Canvas(Modifier.fillMaxSize()) {
                val hatSize = minOf(size.width, size.height) * 0.42f
                translate(left = size.width * 0.50f, top = size.height * 0.13f) {
                    drawSantaHat(hatSize)
                }
            }
        }
    }
}
