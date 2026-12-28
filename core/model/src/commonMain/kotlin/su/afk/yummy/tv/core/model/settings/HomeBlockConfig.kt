package su.afk.yummy.tv.core.model.settings

/** Настройка одного блока главной: [enabled] — показывать ли его; позиция в списке задаёт порядок. */
data class HomeBlockConfig(
    val kind: HomeBlockKind,
    val enabled: Boolean = true,
) {
    companion object {
        /** Стартовая лента: три основных блока и «Скоро выйдет»; остальные доступны в настройке. */
        val default: List<HomeBlockConfig> = HomeBlockKind.entries.map { kind ->
            HomeBlockConfig(
                kind = kind,
                enabled = kind in setOf(
                    HomeBlockKind.CONTINUE_WATCHING,
                    HomeBlockKind.MY_NEW_EPISODES,
                    HomeBlockKind.NEW_RELEASES,
                    HomeBlockKind.ANNOUNCEMENTS,
                ),
            )
        }
    }
}
