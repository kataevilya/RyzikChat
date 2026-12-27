package app.ryzik.chat.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

class LocalStore(context: Context) : SQLiteOpenHelper(context, "ryzik_local.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE users(id TEXT PRIMARY KEY, username TEXT NOT NULL UNIQUE, display_name TEXT NOT NULL, bio TEXT NOT NULL DEFAULT '', avatar_file_id TEXT, email TEXT UNIQUE, password_hash TEXT NOT NULL, public_key TEXT NOT NULL, encrypted_private_key TEXT NOT NULL, created_at INTEGER NOT NULL, last_seen INTEGER NOT NULL, activity_status TEXT NOT NULL DEFAULT '')""")
        db.execSQL("CREATE TABLE sessions(token TEXT PRIMARY KEY, user_id TEXT NOT NULL, device TEXT NOT NULL, created_at INTEGER NOT NULL)")
        db.execSQL("""CREATE TABLE chats(id TEXT PRIMARY KEY, type TEXT NOT NULL, title TEXT NOT NULL, avatar_file_id TEXT, owner_id TEXT, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL)""")
        db.execSQL("CREATE TABLE members(chat_id TEXT NOT NULL, user_id TEXT NOT NULL, role TEXT NOT NULL DEFAULT 'member', joined_at INTEGER NOT NULL, last_read_seq INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(chat_id,user_id))")
        db.execSQL("""CREATE TABLE messages(id TEXT PRIMARY KEY, chat_id TEXT NOT NULL, sender_id TEXT NOT NULL, type TEXT NOT NULL DEFAULT 'text', text TEXT, created_at INTEGER NOT NULL, seq INTEGER NOT NULL, status TEXT NOT NULL DEFAULT 'sent', reply_to_id TEXT, edited_at INTEGER)""")
        db.execSQL("CREATE INDEX idx_msg_chat_seq ON messages(chat_id, seq)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    private fun hash(password: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val d = MessageDigest.getInstance("SHA-256")
        d.update(salt)
        val h = d.digest(password.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(salt, Base64.NO_WRAP) + ":" + Base64.encodeToString(h, Base64.NO_WRAP)
    }
    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 2) return false
        val salt = Base64.decode(parts[0], Base64.NO_WRAP)
        val d = MessageDigest.getInstance("SHA-256")
        d.update(salt)
        val h = d.digest(password.toByteArray(Charsets.UTF_8))
        return MessageDigest.isEqual(h, Base64.decode(parts[1], Base64.NO_WRAP))
    }

    fun now() = System.currentTimeMillis()
    fun newId() = UUID.randomUUID().toString().replace("-", "").take(16)

    fun createUser(username: String, displayName: String, password: String, publicKey: String, encryptedPrivateKey: String, email: String?): Map<String, Any?> {
        val db = writableDatabase
        val id = newId(); val ts = now()
        val cv = ContentValues().apply {
            put("id", id); put("username", username); put("display_name", displayName)
            put("bio", ""); putNull("avatar_file_id"); put("email", email)
            put("password_hash", hash(password)); put("public_key", publicKey)
            put("encrypted_private_key", encryptedPrivateKey); put("created_at", ts); put("last_seen", ts)
            put("activity_status", "")
        }
        db.insertOrThrow("users", null, cv)
        return userById(id)!!
    }

    fun userById(id: String): Map<String, Any?>? = readableDatabase.rawQuery("SELECT * FROM users WHERE id=?", arrayOf(id)).use { c ->
        if (!c.moveToFirst()) return null
        val m = mutableMapOf<String, Any?>()
        for (i in 0 until c.columnCount) m[c.getColumnName(i)] = if (c.isNull(i)) null else c.getString(i)
        m
    }
    fun userByUsername(username: String): Map<String, Any?>? = readableDatabase.rawQuery("SELECT * FROM users WHERE lower(username)=lower(?)", arrayOf(username)).use { c ->
        if (!c.moveToFirst()) return null
        val m = mutableMapOf<String, Any?>(); for (i in 0 until c.columnCount) m[c.getColumnName(i)] = if (c.isNull(i)) null else c.getString(i); m
    }
    fun userByEmail(email: String): Map<String, Any?>? = readableDatabase.rawQuery("SELECT * FROM users WHERE lower(email)=lower(?)", arrayOf(email)).use { c ->
        if (!c.moveToFirst()) return null
        val m = mutableMapOf<String, Any?>(); for (i in 0 until c.columnCount) m[c.getColumnName(i)] = if (c.isNull(i)) null else c.getString(i); m
    }
    fun userByLogin(login: String): Map<String, Any?>? = if (login.contains("@")) userByEmail(login) else userByUsername(login)

    fun createSession(userId: String, device: String): String {
        val token = UUID.randomUUID().toString() + UUID.randomUUID().toString().replace("-", "")
        val cv = ContentValues().apply { put("token", token); put("user_id", userId); put("device", device); put("created_at", now()) }
        writableDatabase.insertOrThrow("sessions", null, cv)
        return token
    }
    fun userIdByToken(token: String): String? = readableDatabase.rawQuery("SELECT user_id FROM sessions WHERE token=?", arrayOf(token)).use { c -> if (c.moveToFirst()) c.getString(0) else null }
    fun deleteSession(token: String) { writableDatabase.delete("sessions", "token=?", arrayOf(token)) }

    fun updateUser(id: String, displayName: String?, bio: String?, avatarFileId: String?, activityStatus: String?): Map<String, Any?>? {
        val cv = ContentValues()
        displayName?.let { cv.put("display_name", it) }
        bio?.let { cv.put("bio", it) }
        if (avatarFileId != null) cv.put("avatar_file_id", avatarFileId)
        activityStatus?.let { cv.put("activity_status", it) }
        if (cv.size() > 0) writableDatabase.update("users", cv, "id=?", arrayOf(id))
        return userById(id)
    }
    fun setEmail(id: String, email: String?) { val cv = ContentValues().apply { if (email==null) putNull("email") else put("email", email) }; writableDatabase.update("users", cv, "id=?", arrayOf(id)) }

    fun searchUsers(q: String, limit: Int = 30): List<Map<String, Any?>> {
        val like = "%${q.lowercase()}%"
        return readableDatabase.rawQuery("SELECT * FROM users WHERE lower(username) LIKE ? OR lower(display_name) LIKE ? LIMIT ?", arrayOf(like, like, limit.toString())).use { c ->
            val out = mutableListOf<Map<String, Any?>>()
            while (c.moveToNext()) { val m = mutableMapOf<String, Any?>(); for (i in 0 until c.columnCount) m[c.getColumnName(i)] = if (c.isNull(i)) null else c.getString(i); out.add(m) }
            out
        }
    }

    fun createDirectChat(me: String, peer: String): Map<String, Any?> {
        readableDatabase.rawQuery("SELECT c.id FROM chats c JOIN members m1 ON m1.chat_id=c.id AND m1.user_id=? JOIN members m2 ON m2.chat_id=c.id AND m2.user_id=? WHERE c.type='direct' LIMIT 1", arrayOf(me, peer)).use { c ->
            if (c.moveToFirst()) return chatById(c.getString(0), me)!!
        }
        val id=newId(); val ts=now()
        val db=writableDatabase
        val cv=ContentValues().apply { put("id",id); put("type","direct"); put("title",""); putNull("avatar_file_id"); putNull("owner_id"); put("created_at",ts); put("updated_at",ts) }
        db.insertOrThrow("chats",null,cv)
        for (u in listOf(me,peer)) { val m=ContentValues().apply { put("chat_id",id); put("user_id",u); put("role","member"); put("joined_at",ts); put("last_read_seq",0) }; db.insertOrThrow("members",null,m) }
        return chatById(id,me)!!
    }

    fun listChats(me: String): List<Map<String, Any?>> {
        val ids = readableDatabase.rawQuery("SELECT chat_id FROM members WHERE user_id=?", arrayOf(me)).use { c -> mutableListOf<String>().also { while(c.moveToNext()) it.add(c.getString(0)) } }
        return ids.mapNotNull { chatById(it, me) }.sortedByDescending { (it["updated_at"]?.toString()?.toLongOrNull() ?: 0L) }
    }

    fun chatById(chatId: String, me: String): Map<String, Any?>? = readableDatabase.rawQuery("SELECT * FROM chats WHERE id=?", arrayOf(chatId)).use { c ->
        if (!c.moveToFirst()) return null
        val m = mutableMapOf<String, Any?>(); for (i in 0 until c.columnCount) m[c.getColumnName(i)] = if (c.isNull(i)) null else c.getString(i)
        val memberIds = readableDatabase.rawQuery("SELECT user_id FROM members WHERE chat_id=?", arrayOf(chatId)).use { mc -> mutableListOf<String>().also { while(mc.moveToNext()) it.add(mc.getString(0)) } }
        m["member_ids"] = memberIds
        val peerId = if (m["type"]=="direct") memberIds.firstOrNull { it != me } else null
        m["peer"] = peerId?.let { userById(it) }
        val last = readableDatabase.rawQuery("SELECT * FROM messages WHERE chat_id=? ORDER BY seq DESC LIMIT 1", arrayOf(chatId)).use { lc ->
            if (!lc.moveToFirst()) null else mutableMapOf<String, Any?>().also { mm -> for (i in 0 until lc.columnCount) mm[lc.getColumnName(i)] = if (lc.isNull(i)) null else lc.getString(i) }
        }
        m["last_message"] = last
        m
    }

    fun listMessages(chatId: String, limit: Int = 50): List<Map<String, Any?>> =
        readableDatabase.rawQuery("SELECT * FROM messages WHERE chat_id=? ORDER BY seq DESC LIMIT ?", arrayOf(chatId, limit.toString())).use { c ->
            val out = mutableListOf<Map<String, Any?>>()
            while (c.moveToNext()) { val m = mutableMapOf<String, Any?>(); for (i in 0 until c.columnCount) m[c.getColumnName(i)] = if (c.isNull(i)) null else c.getString(i); out.add(m) }
            out
        }

    fun sendMessage(chatId: String, senderId: String, text: String, type: String = "text"): Map<String, Any?> {
        val db=writableDatabase
        val seq = readableDatabase.rawQuery("SELECT COALESCE(MAX(seq),0)+1 FROM messages WHERE chat_id=?", arrayOf(chatId)).use { c -> if(c.moveToFirst()) c.getLong(0) else 1L }
        val id=newId(); val ts=now()
        val cv=ContentValues().apply { put("id",id); put("chat_id",chatId); put("sender_id",senderId); put("type",type); put("text",text); put("created_at",ts); put("seq",seq); put("status","sent"); putNull("reply_to_id"); putNull("edited_at") }
        db.insertOrThrow("messages",null,cv)
        db.execSQL("UPDATE chats SET updated_at=? WHERE id=?", arrayOf<Any>(ts, chatId))
        return buildMap<String, Any?> {
            put("id", id); put("chatId", chatId); put("senderId", senderId); put("type", type)
            put("text", text); put("createdAt", ts); put("seq", seq); put("status", "sent")
            put("replyToId", null); put("editedAt", null)
        }
    }
}
