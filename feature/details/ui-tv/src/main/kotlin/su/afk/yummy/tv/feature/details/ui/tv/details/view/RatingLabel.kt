package su.afk.yummy.tv.feature.details.ui.tv.details.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.components.toRatingTextColor
import su.afk.yummy.tv.core.designsystem.theme.tabularNumerals
import su.afk.yummy.tv.feature.details.ui.tv.details.model.ExternalRatingLabel

/** Плашка внешнего рейтинга (Кинопоиск, Шикимори, MAL) — как чипы оценок на Android. */
@Composable
internal fun RatingLabel(rating: ExternalRatingLabel) {
    val color = rating.rating.toRatingTextColor()
    Row(
        modifier = Modifier
            .background(Color.Black.copy(alpha = 0.46f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = rating.label,
            style = MaterialTheme.typography.labelLarge.tabularNumerals(),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            color = color,
        )
    }
}
