package br.com.saviobarbearia.announcements.domain

/** Version 1 data payload. Millisecond timestamps are decimal strings from the sender. */
object RemoteAnnouncementParser {
    fun parse(data: Map<String, String>): NewAnnouncement {
        require(data["type"] == "announcement.v1") { "Tipo de evento não reconhecido." }
        val id = data["eventId"]?.trim().orEmpty()
        val text = data["text"]?.trim().orEmpty()
        require(id.isNotEmpty() && id.length <= 128) { "Identificador inválido." }
        require(text.isNotEmpty() && text.length <= 1000) { "Texto inválido." }
        val createdAt = data["createdAtMillis"]?.toLongOrNull()
        val expiresAt = data["expiresAtMillis"]?.toLongOrNull()
        require(createdAt != null && createdAt > 0L) { "Data de criação inválida." }
        require(expiresAt != null && expiresAt > createdAt) { "Validade inválida." }
        require(expiresAt - createdAt <= ANNOUNCEMENT_TTL_MILLIS) { "Validade maior que 30 minutos." }
        return NewAnnouncement(id, text, createdAt, createdAt, expiresAt)
    }
}
