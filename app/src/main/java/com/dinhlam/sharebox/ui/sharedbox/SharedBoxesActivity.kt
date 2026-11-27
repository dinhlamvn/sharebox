package com.dinhlam.sharebox.ui.sharedbox

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.dinhlam.sharebox.base.ComposeActivity
import com.dinhlam.sharebox.common.AppExtras
import com.dinhlam.sharebox.data.repository.ShareRepository
import com.dinhlam.sharebox.helper.UserHelper
import com.dinhlam.sharebox.model.ShareData
import com.dinhlam.sharebox.router.Router
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class SharedBoxesActivity : ComposeActivity() {
    @Inject internal lateinit var repository: SharedBoxRepository
    @Inject lateinit var shares: ShareRepository
    @Inject lateinit var userHelper: UserHelper
    @Inject lateinit var router: Router

    private var account by mutableStateOf<String?>(null)
    private var selected by mutableStateOf<SharedBoxKey?>(null)
    private var message by mutableStateOf<String?>(null)
    private var busy by mutableStateOf(false)
    private var draftBox by mutableStateOf<SharedBoxKey?>(null)
    private var downloadPost by mutableStateOf<SharedPost?>(null)
    private var sourceId by mutableStateOf<String?>(null)
    private val authListener = FirebaseAuth.AuthStateListener { auth ->
        val next = auth.currentUser?.uid
        if (account != next) {
            selected = null
            draftBox = null
            downloadPost = null
            message = null
            account = next
        }
    }
    private val signIn = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {}
    private val pickAttachment = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val box = draftBox
        draftBox = null
        if (uri != null && box != null) action {
            val mime = contentResolver.getType(uri)
            val name = androidx.documentfile.provider.DocumentFile.fromSingleUri(this, uri)?.name
                ?: if (mime?.startsWith("image/") == true) "Photo" else "File"
            val post = repository.attachment(contentResolver, uri, name, mime?.startsWith("image/") == true)
            repository.publish(box, listOf(post))
        }
    }
    private val saveAttachment = registerForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val post = downloadPost
        downloadPost = null
        if (uri != null && post?.attachment != null) action {
            withContext(Dispatchers.IO) {
                requireNotNull(contentResolver.openOutputStream(uri)).use {
                    it.write(Base64.decode(post.attachment, Base64.DEFAULT))
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        sourceId = intent.getStringExtra(AppExtras.EXTRA_SHARE_ID)
        super.onCreate(savedInstanceState)
        FirebaseAuth.getInstance().addAuthStateListener(authListener)
    }

    override fun onDestroy() {
        FirebaseAuth.getInstance().removeAuthStateListener(authListener)
        super.onDestroy()
    }

    private fun action(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        message = null
        lifecycleScope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                message = error.localizedMessage ?: "Something went wrong. Try again."
            } finally {
                busy = false
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun ContentView() {
        val uid = account
        if (uid == null) {
            SharedBoxesWelcome(
                onBack = ::finish,
                onSignIn = { signIn.launch(router.signIn(true)) },
            )
            return
        }
        val key = selected
        BackHandler(enabled = key != null) { selected = null; message = null }
        Scaffold(topBar = {
            TopAppBar(
                title = { Text("Shared boxes") },
                navigationIcon = { TextButton(onClick = {
                    if (key == null) finish() else { selected = null; message = null }
                }) { Text("Back") } },
            )
        }) { padding ->
            Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                message?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp)) }
                if (key == null) BoxList(uid) else key(key, uid) { Feed(key, uid) }
            }
        }
    }

    @Composable
    private fun BoxList(uid: String) {
        var boxes by remember(uid) { mutableStateOf<List<SharedBox>?>(null) }
        var create by remember { mutableStateOf(false) }
        Observe(uid, repository::inbox) { snapshot ->
            boxes = snapshot.children.flatMap { owner ->
                owner.children.mapNotNull { item ->
                    val key = SharedBoxKey(owner.key ?: return@mapNotNull null, item.key ?: return@mapNotNull null)
                    try {
                        repository.open(key)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        null
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = !busy, onClick = { create = true }) { Text("New shared box") }
            OutlinedButton(onClick = {
                val clipboard = getSystemService(android.content.ClipboardManager::class.java)
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Shared Box ID", uid))
                android.widget.Toast.makeText(this@SharedBoxesActivity, "Member ID copied", android.widget.Toast.LENGTH_SHORT).show()
            }) { Text("Copy my member ID") }
        }
        if (sourceId != null) Text("Choose a box you own to publish the selected item.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                when {
                    boxes == null && message == null -> CircularProgressIndicator()
                    boxes?.isEmpty() == true -> Text("Shared boxes and invitations will appear here.")
                }
            }
            items(boxes.orEmpty().filter { sourceId == null || it.key.owner == uid }, key = { it.key.path }) { box ->
                Card(onClick = { selected = box.key; message = null }) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(box.title, style = MaterialTheme.typography.titleMedium)
                        Text(if (box.key.owner == uid) "Owner" else "Invited")
                    }
                }
            }
        }
        if (create) Entry("New shared box", "Box name", 80, { create = false }) { title ->
            create = false
            action { selected = repository.create(title) }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    private fun Feed(box: SharedBoxKey, uid: String) {
        val owner = box.owner == uid
        var title by remember { mutableStateOf("") }
        var authorized by remember { mutableStateOf(owner) }
        var posts by remember { mutableStateOf<List<SharedPost>?>(null) }
        var before by remember { mutableStateOf<Pair<Long, String>?>(null) }
        var roster by remember { mutableStateOf(emptyList<String>()) }
        var dialog by remember { mutableStateOf<String?>(null) }
        var thread by remember { mutableStateOf<SharedPost?>(null) }

        if (!owner) Observe(box, { repository.membership(box) }) { snapshot ->
            authorized = snapshot.getValue(Boolean::class.java) == true
            if (!authorized) {
                posts = null
                thread = null
                downloadPost = null
                message = "This invitation is no longer available."
            }
        }
        if (!authorized) {
            if (message == null) CircularProgressIndicator()
            return
        }
        Observe(box, { repository.metadata(box) }) { title = it.getValue(String::class.java).orEmpty() }
        Observe(box to before, { repository.posts(box, before) }) { snapshot ->
            posts = snapshot.children.mapNotNull { item ->
                SharedPost(
                    item.key ?: return@mapNotNull null,
                    item.string("kind"), item.string("title"), item.string("text"),
                    item.child("attachment").getValue(String::class.java),
                    item.child("created").getValue(Long::class.java) ?: 0,
                )
            }.reversed()
        }
        if (owner) Observe(box, { repository.members(box) }) { roster = it.children.mapNotNull(DataSnapshot::getKey) }

        Text(title, style = MaterialTheme.typography.headlineMedium)
        if (owner) {
            if (sourceId != null) {
                Button(enabled = !busy && title.isNotBlank(), onClick = { dialog = "publish" }) { Text("Publish selected item") }
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(enabled = !busy, onClick = { dialog = "members" }) { Text("Members") }
                    TextButton(enabled = !busy, onClick = { dialog = "note" }) { Text("Add note") }
                    TextButton(enabled = !busy, onClick = { dialog = "link" }) { Text("Add link") }
                    TextButton(enabled = !busy, onClick = { draftBox = box; pickAttachment.launch(arrayOf("*/*")) }) { Text("Add attachment") }
                }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 16.dp)) {
            item {
                when {
                    posts == null && message == null -> CircularProgressIndicator()
                    posts?.isEmpty() == true -> Text("No posts yet.")
                }
            }
            items(posts.orEmpty(), key = { it.id }) { post ->
                Card {
                    Column(Modifier.fillMaxWidth()) {
                        if (post.kind == "photo" && post.attachment != null) {
                            val bytes = remember(post.attachment) {
                                runCatching { Base64.decode(post.attachment, Base64.DEFAULT) }.getOrNull()
                            }
                            val preview = remember(bytes) {
                                ImageRequest.Builder(this@SharedBoxesActivity)
                                    .data(bytes)
                                    .memoryCachePolicy(CachePolicy.DISABLED)
                                    .diskCachePolicy(CachePolicy.DISABLED)
                                    .build()
                            }
                            AsyncImage(preview, post.title, Modifier.fillMaxWidth().heightIn(max = 260.dp), contentScale = ContentScale.Fit)
                        }
                        Column(Modifier.padding(14.dp)) {
                            Text(post.title, style = MaterialTheme.typography.titleMedium)
                            if (post.text.isNotBlank()) Text(post.text)
                            Row {
                                TextButton(onClick = { thread = post }) { Text("Comments") }
                                if (post.kind == "link") TextButton(onClick = { openLink(post.text) }) { Text("Open link") }
                                if (post.attachment != null) TextButton(onClick = {
                                    downloadPost = post
                                    saveAttachment.launch(post.title)
                                }) { Text("Save attachment") }
                            }
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (before != null) {
                        TextButton(onClick = { posts = null; before = null }) { Text("Latest posts") }
                    }
                    if (posts?.size == 20) {
                        TextButton(onClick = {
                            before = posts?.lastOrNull()?.let { it.created to it.id }
                            posts = null
                        }) { Text("Older posts") }
                    }
                }
            }
        }

        when (dialog) {
            "members" -> AlertDialog(
                onDismissRequest = { dialog = null },
                title = { Text("Box members") },
                text = {
                    LazyColumn(Modifier.heightIn(max = 300.dp)) {
                        item { Text("Ask invitees to copy their member ID from Shared Boxes.") }
                        items(roster, key = { it }) { member ->
                            Column(Modifier.padding(vertical = 6.dp)) {
                                Text(member)
                                TextButton(enabled = !busy, onClick = { dialog = "remove:$member" }) { Text("Remove access") }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { dialog = "invite" }) { Text("Invite") } },
                dismissButton = { TextButton(onClick = { dialog = null }) { Text("Close") } },
            )
            "invite" -> Entry("Invite to $title", "Member ID", 128, { dialog = "members" }) { member ->
                dialog = null
                action {
                    repository.setMember(box, member, true)
                    dialog = "members"
                }
            }
            "note", "link" -> {
                val isLink = dialog == "link"
                Entry(if (isLink) "Add link" else "Add note", if (isLink) "Web address" else "Note", 4000, { dialog = null }) { value ->
                    dialog = null
                    action {
                        if (isLink) require(isWebLink(value)) { "Enter an HTTP or HTTPS address." }
                        repository.publish(box, listOf(SharedPost("", if (isLink) "link" else "note", if (isLink) "Link" else "Note", value, null)))
                    }
                }
            }
            "publish" -> Confirm("Publish to $title?", "People invited to this box will be able to see the selected item.", { dialog = null }) {
                dialog = null
                action {
                    val source = requireNotNull(shares.findOneRaw(requireNotNull(sourceId))) { "This item is unavailable." }
                    require(source.shareUserId == userHelper.getCurrentUserId() && source.shareBoxId != null) { "Choose an item from your library." }
                    repository.publish(box, prepare(source.shareData, source.shareNote.orEmpty()))
                    sourceId = null
                }
            }
            else -> dialog?.takeIf { it.startsWith("remove:") }?.let { command ->
                Confirm("Remove box access?", "This member will lose access to the shared feed.", { dialog = "members" }) {
                    dialog = null
                    action {
                        repository.setMember(box, command.substringAfter(':'), false)
                        dialog = "members"
                    }
                }
            }
        }
        thread?.let { post -> key(post.id) { Comments(box, post, { thread = null }) } }
    }

    @Composable
    private fun Comments(box: SharedBoxKey, post: SharedPost, close: () -> Unit) {
        var comments by remember { mutableStateOf(emptyList<SharedComment>()) }
        var draft by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        Observe(post.id, { repository.comments(box, post.id) }, onError = { error = it }) { snapshot ->
            comments = snapshot.children.map { SharedComment(it.string("author"), it.string("text")) }
        }
        AlertDialog(
            onDismissRequest = close,
            title = { Text("Comments") },
            text = {
                Column {
                    LazyColumn(Modifier.heightIn(max = 240.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (comments.isEmpty()) item { Text("No comments yet.") }
                        items(comments) {
                            Text(it.author, style = MaterialTheme.typography.labelLarge)
                            Text(it.text)
                        }
                    }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    OutlinedTextField(draft, { draft = it.take(1500) }, label = { Text("Write a comment") }, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(enabled = draft.isNotBlank() && !busy, onClick = {
                    action {
                        try {
                            repository.comment(box, post.id, draft.trim())
                            draft = ""
                            error = null
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            error = failure.localizedMessage ?: "Couldn’t post your comment."
                        }
                    }
                }) { Text("Post") }
            },
            dismissButton = { TextButton(onClick = close) { Text("Close") } },
        )
    }

    @Composable
    private fun Observe(
        identity: Any,
        flow: () -> Flow<DataSnapshot>,
        onError: (String) -> Unit = { message = it },
        update: suspend (DataSnapshot) -> Unit,
    ) {
        val lifecycle = LocalLifecycleOwner.current.lifecycle
        LaunchedEffect(identity, lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                flow().catch { onError(it.localizedMessage ?: "Couldn’t load this box.") }.collect(update)
            }
        }
    }

    @Composable
    private fun Entry(title: String, label: String, limit: Int, close: () -> Unit, submit: (String) -> Unit) {
        var text by remember(title, label) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = close,
            title = { Text(title) },
            text = { OutlinedTextField(text, { text = it.take(limit) }, label = { Text(label) }, singleLine = limit < 200) },
            confirmButton = { TextButton(enabled = text.isNotBlank() && !busy, onClick = { submit(text.trim()) }) { Text("Continue") } },
            dismissButton = { TextButton(onClick = close) { Text("Cancel") } },
        )
    }

    @Composable
    private fun Confirm(title: String, body: String, close: () -> Unit, confirm: () -> Unit) {
        AlertDialog(onDismissRequest = close, title = { Text(title) }, text = { Text(body) },
            confirmButton = { TextButton(onClick = confirm) { Text("Confirm") } },
            dismissButton = { TextButton(onClick = close) { Text("Cancel") } })
    }

    private suspend fun prepare(data: ShareData, note: String): List<SharedPost> = when (data) {
        is ShareData.ShareText -> {
            require(data.text.length <= 4000) { "Shared notes can contain up to 4,000 characters." }
            listOf(SharedPost("", "note", note.take(160).ifBlank { "Note" }, data.text, null))
        }
        is ShareData.ShareUrl -> {
            require(isWebLink(data.url) && data.url.length <= 4000) { "This link cannot be published." }
            listOf(SharedPost("", "link", note.take(160).ifBlank { "Link" }, data.url, null))
        }
        is ShareData.ShareImage -> listOf(repository.attachment(contentResolver, data.uri, "Photo", true, note))
        is ShareData.ShareImages -> {
            require(data.uris.size in 1..8) { "Publish up to eight photos at a time." }
            data.uris.map { repository.attachment(contentResolver, it, "Photo", true, note) }
        }
        is ShareData.ShareFile -> listOf(repository.attachment(contentResolver, data.uri, data.fileName, false, note))
        else -> error("This item type cannot be published.")
    }

    private fun openLink(value: String) {
        if (!isWebLink(value)) return
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(value)))
        } catch (_: android.content.ActivityNotFoundException) {
            message = "No browser is available."
        }
    }

    private fun isWebLink(value: String): Boolean = Uri.parse(value).let {
        it.scheme in listOf("http", "https") && !it.host.isNullOrBlank()
    }

    private fun DataSnapshot.string(name: String) = child(name).getValue(String::class.java).orEmpty()

    companion object {
        fun intent(context: Context, shareId: String? = null) =
            Intent(context, SharedBoxesActivity::class.java).putExtra(AppExtras.EXTRA_SHARE_ID, shareId)
    }
}
