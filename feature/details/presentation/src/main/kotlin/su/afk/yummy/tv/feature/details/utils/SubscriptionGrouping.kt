package su.afk.yummy.tv.feature.details.utils

import su.afk.yummy.tv.feature.details.details.model.SubscriptionOption

/** Группа подписок одного балансера (плеера): заголовок + его озвучки. */
data class SubscriptionGroup(
    val player: String,
    val options: List<SubscriptionOption>,
) {
    val subscribedCount: Int get() = options.count { it.isSubscribed }
}

/**
 * Группирует варианты подписок по балансеру, сохраняя порядок первого появления
 * плеера в списке. Внутри группы сначала подписанные, затем по имени озвучки —
 * так включённые варианты всегда наверху и не теряются при прокрутке.
 */
fun groupSubscriptionsByPlayer(options: List<SubscriptionOption>): List<SubscriptionGroup> =
    options
        .groupBy { it.player }
        .map { (player, items) ->
            SubscriptionGroup(
                player = player,
                options = items.sortedWith(
                    compareByDescending<SubscriptionOption> { it.isSubscribed }
                        .thenBy { it.dubbing },
                ),
            )
        }
