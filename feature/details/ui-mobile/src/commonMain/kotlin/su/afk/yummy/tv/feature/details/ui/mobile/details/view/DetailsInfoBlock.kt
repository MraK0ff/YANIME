package su.afk.yummy.tv.feature.details.ui.mobile.details.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import su.afk.yummy.tv.core.designsystem.theme.YummyShapeTokens
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.feature.details.resources.Res
import su.afk.yummy.tv.feature.details.resources.details_full_genres
import su.afk.yummy.tv.feature.details.resources.details_mobile_creators
import su.afk.yummy.tv.feature.details.resources.details_mobile_less
import su.afk.yummy.tv.feature.details.resources.details_mobile_more
import su.afk.yummy.tv.feature.details.resources.details_mobile_studios

/**
 * Студии, создатели, жанры и сокращённое описание под кнопками.
 * Длинное описание разворачивается по «Подробнее…»; другие названия — в шторке по (i).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DetailsInfoBlock(
    details: AnimeDetails,
    onGenreSelected: (Int) -> Unit,
    onStudioSelected: (id: Int, url: String?) -> Unit,
    onDirectorSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(YummySpacing.Medium - 2.dp),
    ) {
        DetailsInfoRelationRow(
            icon = Icons.Outlined.Business,
            groups = listOf(
                DetailsInfoRelationGroup(
                    label = stringResource(Res.string.details_mobile_studios),
                    items = details.studios.map { studio ->
                        Triple(studio.title, studio.id) { studio.id?.let { onStudioSelected(it, studio.url) } }
                    },
                ),
                DetailsInfoRelationGroup(
                    label = stringResource(Res.string.details_mobile_creators),
                    items = details.creators.map { creator ->
                        Triple(creator.title, creator.id) { creator.id?.let(onDirectorSelected) }
                    },
                ),
            ),
        )
        DetailsInfoRelationRow(
            icon = Icons.Outlined.Category,
            groups = listOf(
                DetailsInfoRelationGroup(
                    label = stringResource(Res.string.details_full_genres),
                    items = details.genres.map { genre ->
                        Triple(genre.title, genre.id) { genre.id?.let(onGenreSelected) }
                    },
                ),
            ),
        )
        if (details.description.isNotBlank()) {
            var expanded by rememberSaveable { mutableStateOf(false) }
            var overflows by remember { mutableStateOf(false) }
            Text(
                text = details.description,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 24.sp,
                maxLines = if (expanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow },
            )
            if (overflows || expanded) {
                Text(
                    text = stringResource(if (expanded) Res.string.details_mobile_less else Res.string.details_mobile_more),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(YummyShapeTokens.Compact)
                        .clickable { expanded = !expanded }
                        .padding(horizontal = YummySpacing.Small, vertical = YummySpacing.XSmall),
                )
            }
        }
    }
}

private class DetailsInfoRelationGroup(
    val label: String,
    val items: List<Triple<String, Int?, () -> Unit>>,
)

/** Строка «иконка Подпись: элемент, элемент Подпись: …»; элементы с id кликабельны. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsInfoRelationRow(
    icon: ImageVector,
    groups: List<DetailsInfoRelationGroup>,
) {
    val visible = groups
        .map { group -> DetailsInfoRelationGroup(group.label, group.items.filter { it.first.isNotBlank() }) }
        .filter { it.items.isNotEmpty() }
    if (visible.isEmpty()) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(YummySpacing.Medium),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier
                .padding(top = 2.dp)
                .size(YummySpacing.Large + YummySpacing.Small / 2),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(YummySpacing.Small)) {
            visible.forEachIndexed { groupIndex, group ->
                Text(
                    text = "${group.label}:",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                )
                group.items.forEachIndexed { index, (title, id, onClick) ->
                    val separated = index < group.items.lastIndex || groupIndex < visible.lastIndex
                    Text(
                        text = if (separated) "$title," else title,
                        style = MaterialTheme.typography.bodyLarge,
                        textDecoration = if (id != null) TextDecoration.Underline else null,
                        modifier = if (id != null) Modifier.clickable(onClick = onClick) else Modifier,
                    )
                }
            }
        }
    }
}
