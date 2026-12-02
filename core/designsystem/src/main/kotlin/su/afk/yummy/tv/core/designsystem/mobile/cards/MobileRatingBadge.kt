package su.afk.yummy.tv.core.designsystem.mobile.cards

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.components.RatingBadge

@Composable
fun MobileRatingBadge(
    rating: Double,
    modifier: Modifier = Modifier,
    showStar: Boolean = true,
    scale: Float = 1f,
    shape: Shape = RoundedCornerShape(4.dp * scale),
) {
    RatingBadge(
        rating = rating,
        modifier = modifier,
        showStar = showStar,
        scale = scale,
        shape = shape,
    )
}
