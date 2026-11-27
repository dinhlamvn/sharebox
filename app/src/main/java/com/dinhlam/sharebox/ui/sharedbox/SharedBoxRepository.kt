package com.dinhlam.sharebox.ui.sharedbox

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject

internal data class SharedBoxKey(val owner: String, val id: String) {
    val path get() = "sharedBoxes/$owner/$id"
}
internal data class SharedBox(val key: SharedBoxKey, val title: String)
internal data class SharedPost(
    val id: String,
    val kind: String,
    val title: String,
    val text: String,
    val attachment: String?,
    val created: Long = 0,
)
internal data class SharedComment(val author: String, val text: String)

internal class SharedBoxRepository @Inject constructor(database: FirebaseDatabase) {
    private val root = database.reference
    val user get() = FirebaseAuth.getInstance().currentUser
    private val uid get() = requireNotNull(user).uid

    fun inbox() = root.child("sharedBoxInbox/$uid").snapshots()
    fun metadata(key: SharedBoxKey) = root.child("${key.path}/title").snapshots()
    fun membership(key: SharedBoxKey) = root.child("${key.path}/members/$uid").snapshots()
    fun members(key: SharedBoxKey) = root.child("${key.path}/members").snapshots()
    fun posts(key: SharedBoxKey, before: Pair<Long, String>?): kotlinx.coroutines.flow.Flow<DataSnapshot> {
        val ordered = root.child("${key.path}/posts").orderByChild("created")
        val page = before?.let { (time, id) -> ordered.endBefore(time.toDouble(), id) } ?: ordered
        return page.limitToLast(20).snapshots()
    }
    fun comments(key: SharedBoxKey, post: String) =
        root.child("${key.path}/comments/$post").orderByChild("created").limitToLast(100).snapshots()

    suspend fun open(key: SharedBoxKey): SharedBox? =
        root.child("${key.path}/title").get().await().getValue(String::class.java)?.let { SharedBox(key, it) }

    suspend fun create(title: String): SharedBoxKey {
        val owner = uid
        val id = requireNotNull(root.child("sharedBoxes/$owner").push().key)
        val key = SharedBoxKey(owner, id)
        root.updateChildren(mapOf(
            "${key.path}/title" to title,
            "sharedBoxInbox/$owner/$owner/$id" to true,
        )).await()
        return key
    }

    suspend fun setMember(key: SharedBoxKey, member: String, invited: Boolean) {
        require(uid == key.owner && member != uid && member.matches(Regex("[A-Za-z0-9_-]{1,128}"))) {
            "Enter another member’s ShareBox ID."
        }
        val value = true.takeIf { invited }
        root.updateChildren(mapOf(
            "${key.path}/members/$member" to value,
            "sharedBoxInbox/$member/${key.owner}/${key.id}" to value,
        )).await()
    }

    suspend fun publish(key: SharedBoxKey, posts: List<SharedPost>) {
        require(uid == key.owner)
        val destination = root.child("${key.path}/posts")
        destination.updateChildren(posts.associate { post ->
            requireNotNull(destination.push().key) to mapOf(
                "kind" to post.kind,
                "title" to post.title,
                "text" to post.text,
                "attachment" to post.attachment,
                "created" to ServerValue.TIMESTAMP,
            )
        }).await()
    }

    suspend fun comment(key: SharedBoxKey, post: String, text: String) {
        val account = requireNotNull(user)
        root.child("${key.path}/comments/$post").push().setValue(mapOf(
            "uid" to account.uid,
            "author" to account.displayName.orEmpty().ifBlank { "Member" }.take(80),
            "text" to text,
            "created" to ServerValue.TIMESTAMP,
        )).await()
    }

    suspend fun attachment(resolver: ContentResolver, uri: Uri, title: String, photo: Boolean, note: String = "") =
        withContext(Dispatchers.IO) {
            val original = requireNotNull(resolver.openInputStream(uri)) { "Couldn’t read this attachment." }.use { input ->
                val buffer = ByteArray(ATTACHMENT_LIMIT + 1)
                var size = 0
                while (size < buffer.size) {
                    val read = input.read(buffer, size, buffer.size - size)
                    if (read < 0) break
                    size += read
                }
                buffer.copyOf(size)
            }
            require(original.isNotEmpty()) { "This attachment is empty." }
            val resized = original.size > ATTACHMENT_LIMIT && photo
            val bytes = if (resized) compressPhoto(resolver, uri) else original
            require(bytes.size <= ATTACHMENT_LIMIT) { "Choose a file up to 512 KB." }
            val name = if (resized) title.substringBeforeLast('.').take(156) + ".jpg" else title.take(160)
            SharedPost("", if (photo) "photo" else "file", name, note.take(4000), Base64.encodeToString(bytes, Base64.NO_WRAP))
        }

    private fun compressPhoto(resolver: ContentResolver, uri: Uri): ByteArray {
        val bitmap = if (Build.VERSION.SDK_INT >= 28) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                val ratio = (1280f / maxOf(info.size.width, info.size.height)).coerceAtMost(1f)
                decoder.setTargetSize(
                    (info.size.width * ratio).toInt().coerceAtLeast(1),
                    (info.size.height * ratio).toInt().coerceAtLeast(1),
                )
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            options.inSampleSize = 1
            while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize > 1280) {
                options.inSampleSize *= 2
            }
            options.inJustDecodeBounds = false
            requireNotNull(resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }) {
                "Couldn’t resize this photo."
            }
        }
        return try {
            val output = ByteArrayOutputStream()
            for (quality in listOf(85, 70, 55, 40)) {
                output.reset()
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)) { "Couldn’t resize this photo." }
                if (output.size() <= ATTACHMENT_LIMIT) return output.toByteArray()
            }
            error("Choose a smaller photo.")
        } finally {
            bitmap.recycle()
        }
    }

    private fun Query.snapshots() = callbackFlow {
        val query = this@snapshots
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) { trySend(snapshot) }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    private companion object {
        const val ATTACHMENT_LIMIT = 512 * 1024
    }
}
