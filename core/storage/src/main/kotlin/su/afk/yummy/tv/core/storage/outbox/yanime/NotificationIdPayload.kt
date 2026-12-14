package su.afk.yummy.tv.core.storage.outbox.yanime

data class NotificationIdPayload(val notificationId: Int) {
    fun encode(): String = notificationId.toString()
    companion object {
        fun decode(payload: String): NotificationIdPayload = NotificationIdPayload(payload.toInt())
    }
}
