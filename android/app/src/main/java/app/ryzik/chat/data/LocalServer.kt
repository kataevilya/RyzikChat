package app.ryzik.chat.data

import android.content.Context
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.*
import java.util.concurrent.atomic.AtomicReference

object LocalServer {
    private val engineRef = AtomicReference<EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration>?>(null)
    @Volatile var port: Int = 8080
        private set
    val isRunning: Boolean get() = engineRef.get() != null
    fun stop() { engineRef.getAndSet(null)?.stop(500, 1000) }

    private fun userJson(u: Map<String, Any?>, self: Boolean = false): JsonObject = buildJsonObject {
        put("id", JsonPrimitive((u["id"] ?: "").toString()))
        put("username", JsonPrimitive((u["username"] ?: "").toString()))
        put("displayName", JsonPrimitive((u["display_name"] ?: "").toString()))
        put("bio", JsonPrimitive((u["bio"] ?: "").toString()))
        put("avatarFileId", u["avatar_file_id"]?.toString()?.let { JsonPrimitive(it) } ?: JsonNull)
        put("isAdmin", JsonPrimitive(false)); put("isPremium", JsonPrimitive(false)); put("isVerified", JsonPrimitive(false))
        put("lastSeen", JsonPrimitive((u["last_seen"]?.toString()?.toLongOrNull() ?: 0L)))
        put("createdAt", JsonPrimitive((u["created_at"]?.toString()?.toLongOrNull() ?: 0L)))
        put("online", JsonPrimitive(false))
        put("activityStatus", JsonPrimitive((u["activity_status"] ?: "").toString()))
        if (self) {
            put("email", u["email"]?.toString()?.let { JsonPrimitive(it) } ?: JsonNull)
            put("emailVerified", JsonPrimitive(false))
            put("has2fa", JsonPrimitive(false)); put("twofaHint", JsonPrimitive("")); put("flux", JsonPrimitive(0))
        }
    }

    private suspend fun ApplicationCall.authed(store: LocalStore): Pair<String, Map<String, Any?>>? {
        val h = request.headers[HttpHeaders.Authorization] ?: ""
        val token = if (h.startsWith("Bearer ", true)) h.substring(7).trim() else ""
        val uid = token.takeIf { it.isNotBlank() }?.let { store.userIdByToken(it) }
        val user = uid?.let { store.userById(it) }
        if (token.isBlank() || uid == null || user == null) {
            respond(HttpStatusCode.Unauthorized, mapOf("ok" to false, "error" to "unauthorized")); return null
        }
        return token to user
    }

    private fun msgJson(m: Map<String, Any?>): JsonObject = buildJsonObject {
        put("id", JsonPrimitive((m["id"] ?: "").toString()))
        put("chatId", JsonPrimitive((m["chat_id"] ?: m["chatId"] ?: "").toString()))
        put("senderId", JsonPrimitive((m["sender_id"] ?: m["senderId"] ?: "").toString()))
        put("type", JsonPrimitive((m["type"] ?: "text").toString()))
        put("text", m["text"]?.toString()?.let { JsonPrimitive(it) } ?: JsonNull)
        put("content", buildJsonObject { put("text", m["text"]?.toString()?.let { JsonPrimitive(it) } ?: JsonNull) })
        put("createdAt", JsonPrimitive((m["created_at"] ?: m["createdAt"])?.toString()?.toLongOrNull() ?: 0L))
        put("seq", JsonPrimitive((m["seq"])?.toString()?.toLongOrNull() ?: 0L))
        put("status", JsonPrimitive((m["status"] ?: "sent").toString()))
        put("replyToId", m["reply_to_id"]?.toString()?.let { JsonPrimitive(it) } ?: JsonNull)
        put("editedAt", m["edited_at"]?.toString()?.toLongOrNull()?.let { JsonPrimitive(it) } ?: JsonNull)
    }

    private fun chatJson(c: Map<String, Any?>, me: String): JsonObject {
        val peer = (c["peer"] as? Map<String, Any?>)
        val last = (c["last_message"] as? Map<String, Any?>)
        val type = (c["type"] ?: "direct").toString()
        val title = (c["title"] ?: "").toString().ifBlank { peer?.get("display_name")?.toString() ?: "Чат" }
        return buildJsonObject {
            put("id", JsonPrimitive((c["id"] ?: "").toString()))
            put("type", JsonPrimitive(type))
            put("title", JsonPrimitive(title))
            put("avatarFileId", (peer?.get("avatar_file_id") ?: c["avatar_file_id"])?.toString()?.let { JsonPrimitive(it) } ?: JsonNull)
            put("ownerId", c["owner_id"]?.toString()?.let { JsonPrimitive(it) } ?: JsonNull)
            put("createdAt", JsonPrimitive((c["created_at"]?.toString()?.toLongOrNull() ?: 0L)))
            put("updatedAt", JsonPrimitive((c["updated_at"]?.toString()?.toLongOrNull() ?: 0L)))
            put("lastMessage", last?.let { msgJson(it) } ?: JsonNull)
            put("unread", JsonPrimitive(0))
            put("pinned", JsonPrimitive(false)); put("muted", JsonPrimitive(false)); put("archived", JsonPrimitive(false))
            put("membersCount", JsonPrimitive(((c["member_ids"] as? List<*>)?.size ?: 0)))
            put("peer", peer?.let { userJson(it, false) } ?: JsonNull)
            put("lastReadSeq", JsonPrimitive(0))
        }
    }

    fun start(context: Context, port: Int = 8080): Int {
        if (engineRef.get() != null) return this.port
        val store = LocalStore(context.applicationContext)
        val engine = embeddedServer(CIO, host = "127.0.0.1", port = port) {
            install(ContentNegotiation) { json(AppJson) }
            install(StatusPages) {
                exception<Throwable> { call, cause ->
                    call.respond(HttpStatusCode.BadRequest, mapOf("ok" to false, "error" to (cause.message ?: "error")))
                }
            }
            routing {
                get("/api/health") { call.respond(mapOf("ok" to true, "local" to true)) }
                get("/api/season") { call.respond(mapOf("season" to "none", "available" to listOf("none","winter","spring","summer","autumn"))) }
                get("/api/contacts") { call.authed(store) ?: return@get; call.respond(emptyList<JsonObject>()) }
                get("/api/blocks") { call.authed(store) ?: return@get; call.respond(emptyList<JsonObject>()) }
                get("/api/sessions") { call.authed(store) ?: return@get; call.respond(emptyList<JsonObject>()) }
                get("/api/stickers") { call.authed(store) ?: return@get; call.respond(emptyList<JsonObject>()) }
                post("/api/sessions/terminate-others") { call.authed(store) ?: return@post; call.respond(mapOf("ok" to true)) }

                post("/api/auth/register") {
                    val b = call.receive<JsonObject>()
                    val username = b["username"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                    val displayName = b["displayName"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty().ifBlank { username }
                    val password = b["password"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val publicKey = b["publicKey"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val encryptedPrivateKey = b["encryptedPrivateKey"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val email = b["email"]?.jsonPrimitive?.contentOrNull?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
                    val device = b["device"]?.jsonPrimitive?.contentOrNull ?: "Android"
                    if (username.length < 3) { call.respond(HttpStatusCode.BadRequest, mapOf("ok" to false, "error" to "bad_username")); return@post }
                    if (password.length < 4 || publicKey.isBlank()) { call.respond(HttpStatusCode.BadRequest, mapOf("ok" to false, "error" to "bad_input")); return@post }
                    if (store.userByUsername(username) != null) { call.respond(HttpStatusCode.Conflict, mapOf("ok" to false, "error" to "username_taken")); return@post }
                    if (email != null && store.userByEmail(email) != null) { call.respond(HttpStatusCode.Conflict, mapOf("ok" to false, "error" to "email_taken")); return@post }
                    val u = store.createUser(username, displayName, password, publicKey, encryptedPrivateKey, email)
                    val token = store.createSession(u["id"].toString(), device)
                    call.respond(mapOf("token" to token, "user" to userJson(u, true), "encryptedPrivateKey" to encryptedPrivateKey))
                }

                post("/api/auth/login") {
                    val b = call.receive<JsonObject>()
                    val ident = (b["login"]?.jsonPrimitive?.contentOrNull ?: b["username"]?.jsonPrimitive?.contentOrNull ?: "").trim()
                    val password = b["password"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val device = b["device"]?.jsonPrimitive?.contentOrNull ?: "Android"
                    val u = store.userByLogin(ident)
                    if (u == null || !store.verify(password, (u["password_hash"] ?: "").toString())) {
                        call.respond(HttpStatusCode.Unauthorized, mapOf("ok" to false, "error" to "bad_credentials")); return@post
                    }
                    val token = store.createSession(u["id"].toString(), device)
                    call.respond(mapOf("token" to token, "user" to userJson(u, true), "encryptedPrivateKey" to (u["encrypted_private_key"] ?: "").toString()))
                }

                post("/api/auth/logout") {
                    val a = call.authed(store) ?: return@post
                    store.deleteSession(a.first)
                    call.respond(mapOf("ok" to true))
                }

                get("/api/me") {
                    val a = call.authed(store) ?: return@get
                    call.respond(userJson(a.second, true))
                }

                patch("/api/me") {
                    val a = call.authed(store) ?: return@patch
                    val b = call.receive<JsonObject>()
                    val u = store.updateUser(
                        a.second["id"].toString(),
                        b["displayName"]?.jsonPrimitive?.contentOrNull,
                        b["bio"]?.jsonPrimitive?.contentOrNull,
                        b["avatarFileId"]?.jsonPrimitive?.contentOrNull,
                        b["activityStatus"]?.jsonPrimitive?.contentOrNull,
                    )
                    call.respond(userJson(u!!, true))
                }

                patch("/api/me/email") {
                    val a = call.authed(store) ?: return@patch
                    val b = call.receive<JsonObject>()
                    val password = b["password"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (!store.verify(password, (a.second["password_hash"] ?: "").toString())) {
                        call.respond(HttpStatusCode.Unauthorized, mapOf("ok" to false, "error" to "bad_password")); return@patch
                    }
                    val email = b["email"]?.jsonPrimitive?.contentOrNull?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
                    if (email != null) {
                        val taken = store.userByEmail(email)
                        if (taken != null && taken["id"].toString() != a.second["id"].toString()) {
                            call.respond(HttpStatusCode.Conflict, mapOf("ok" to false, "error" to "email_taken")); return@patch
                        }
                    }
                    store.setEmail(a.second["id"].toString(), email)
                    call.respond(userJson(store.userById(a.second["id"].toString())!!, true))
                }

                get("/api/users/search") {
                    call.authed(store) ?: return@get
                    val q = call.request.queryParameters["q"]?.trim().orEmpty()
                    val users = if (q.isBlank()) emptyList() else store.searchUsers(q).map { userJson(it, false) }
                    call.respond(users)
                }

                get("/api/users/{id}") {
                    call.authed(store) ?: return@get
                    val u = store.userById(call.parameters["id"] ?: "")
                    if (u == null) { call.respond(HttpStatusCode.NotFound, mapOf("ok" to false, "error" to "not_found")); return@get }
                    call.respond(userJson(u, false))
                }

                get("/api/chats") {
                    val a = call.authed(store) ?: return@get
                    val me = a.second["id"].toString()
                    val chats = store.listChats(me).map { c -> chatJson(c, me) }
                    call.respond(chats)
                }

                post("/api/chats/direct") {
                    val a = call.authed(store) ?: return@post
                    val b = call.receive<JsonObject>()
                    val peerId = b["userId"]?.jsonPrimitive?.contentOrNull ?: ""
                    val me = a.second["id"].toString()
                    if (peerId.isBlank() || store.userById(peerId) == null) { call.respond(HttpStatusCode.BadRequest, mapOf("ok" to false, "error" to "bad_user")); return@post }
                    call.respond(chatJson(store.createDirectChat(me, peerId), me))
                }

                get("/api/chats/{id}/messages") {
                    val a = call.authed(store) ?: return@get
                    val chatId = call.parameters["id"] ?: ""
                    val msgs = store.listMessages(chatId).map { msgJson(it) }
                    call.respond(msgs)
                }

                post("/api/chats/{id}/messages") {
                    val a = call.authed(store) ?: return@post
                    val chatId = call.parameters["id"] ?: ""
                    val b = call.receive<JsonObject>()
                    val text = b["text"]?.jsonPrimitive?.contentOrNull ?: b["content"]?.jsonObject?.get("text")?.jsonPrimitive?.contentOrNull ?: ""
                    val msg = store.sendMessage(chatId, a.second["id"].toString(), text, "text")
                    call.respond(msgJson(msg))
                }
            }
        }
        engine.start(wait = false)
        engineRef.set(engine)
        this.port = port
        return port
    }
}
