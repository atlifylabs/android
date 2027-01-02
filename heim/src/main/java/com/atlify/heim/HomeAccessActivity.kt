package com.atlify.heim

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import com.atlify.eink.ui.AtlifyEinkTheme
import kotlinx.coroutines.*
import org.json.JSONObject

private const val VALUE = "enrollment"

internal enum class Page {
    BUSY, REQUEST, RETRY, BACKUP, CODE, RECOVER, INPUT, REPLACE, DONE, FAILED
}

/** One short foreground operation. Only the locator and an expiring challenge cross app boundaries. */
abstract class HomeAccessActivity : ComponentActivity() {
    protected abstract fun phone(action: String, input: String): String
    protected abstract fun dark(systemDark: Boolean): Boolean

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
    private val app by lazy { requireNotNull(HomePeer.identify(packageName)).name }
    private val peer by lazy {
        requireNotNull(if (app == "Heim") HomePeer.identify(callingPackage) else HomePeer.manager(packageName))
    }
    private val pending by lazy { getSharedPreferences("heim-setup", MODE_PRIVATE) }
    private var page by mutableStateOf(Page.BUSY)
    private var message by mutableStateOf("")
    private var request = ""
    private var file = ""
    private var code = ""
    private var running = false

    companion object {
        private fun trusted(context: Context, peer: HomePeer): Boolean = runCatching {
            context.packageManager.checkSignatures(context.packageName, peer.id) == PackageManager.SIGNATURE_MATCH
        }.getOrDefault(false)

        fun hasPeer(context: Context): Boolean =
            HomePeer.manager(context.packageName)?.let { trusted(context, it) } == true
    }

    private fun display(next: Page, text: String = "") {
        message = text
        page = next
    }

    private fun complete(value: String? = null) {
        val reply = Intent()
        if (value != null) reply.putExtra(VALUE, value)
        setResult(RESULT_OK, reply)
        finish()
    }

    private fun work(
        error: String,
        retry: Page = Page.FAILED,
        run: () -> String,
        done: (String) -> Unit,
    ) {
        if (running) return
        running = true
        display(Page.BUSY)
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) { run() }
                running = false
                done(result)
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                running = false
                display(retry, error)
            }
        }
    }

    private fun askPeer(action: String, value: String = "") {
        if (!trusted(this, peer)) {
            display(Page.FAILED, "Install matching signed versions of both apps to share a home.")
            return
        }
        val target = Intent(action).setClassName(peer.id, peer.base + ".HomeAccess").addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
        target.putExtra(VALUE, value)
        try {
            if (action == "locate") locate.launch(target) else review.launch(target)
        } catch (_: Exception) {
            display(Page.FAILED, "Update " + peer.name + " to use this home.")
        }
    }

    private val locate = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val locator = it.data?.getStringExtra(VALUE)
        if (it.resultCode != RESULT_OK || locator.isNullOrEmpty()) {
            display(Page.FAILED, "Set up Atlify Home in " + peer.name + " first, then try again.")
        } else {
            work("Could not start a new collection. Check this app’s Heim settings.", run = {
                val proposal = phone("start-client", locator)
                val group = JSONObject(proposal).getString("group")
                check(pending.edit().putString("group", group).commit())
                JSONObject(proposal).getString("request")
            }) { proposal -> askPeer("review", proposal) }
        }
    }

    private val review = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val id = pending.getString("group", null)
        if (id != null && it.resultCode == RESULT_OK && it.data?.getStringExtra(VALUE) == id) {
            finishLink()
        } else if (id != null && it.resultCode == RESULT_FIRST_USER) {
            discard()
        } else {
            // An interrupted handoff may already have been approved.
            display(Page.RETRY, "Setup stopped. Resume if you approved the request, or discard it.")
        }
    }

    private fun finishLink() {
        work("Check the home connection. If the request expired, discard it and start again.", Page.RETRY, {
            phone("confirm-client", requireNotNull(pending.getString("group", null)))
        }) {
            pending.edit().clear().apply()
            setResult(RESULT_OK)
            display(Page.DONE, "Connected to Heim. Turn on sync in $app when you’re ready. Direct sync still works independently.")
        }
    }

    private fun decline() {
        if (page == Page.REQUEST) setResult(RESULT_FIRST_USER)
        finish()
    }

    private fun discard() {
        work("Could not discard the request.", run = {
            phone("discard-client", requireNotNull(pending.getString("group", null)))
        }) {
            pending.edit().clear().apply()
            finish()
        }
    }

    private fun readFile(uri: Uri): String {
        check(uri.scheme == "content")
        val bytes = ByteArray(8193)
        var n = 0
        requireNotNull(contentResolver.openInputStream(uri)).use { input ->
            while (n < bytes.size) {
                val count = input.read(bytes, n, bytes.size - n)
                if (count < 0) break
                require(count > 0)
                n += count
            }
        }
        require(n in 6..8192)
        return String(bytes, 0, n, Charsets.US_ASCII).trim().also {
            require(it.startsWith("ahk1:") && !it.contains('\n'))
        }
    }

    private val save = registerForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri == null) display(Page.BACKUP)
        else work("Could not verify the saved file. Choose a different location.", Page.BACKUP, {
            require(uri.scheme == "content")
            val kit = phone("create", "")
            val encrypted = kit.substringBefore('\n')
            requireNotNull(contentResolver.openOutputStream(uri, "wt")).use { it.write(encrypted.toByteArray()) }
            check(readFile(uri) == encrypted)
            kit
        }) { kit ->
            file = kit.substringBefore('\n')
            code = kit.substringAfter('\n')
            display(Page.CODE)
        }
    }

    private val open = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) display(Page.RECOVER)
        else work("Choose a valid Heim recovery file.", Page.RECOVER, { readFile(uri) }) {
            file = it
            display(Page.INPUT)
        }
    }

    private fun submit(input: String) {
        when (page) {
            Page.REQUEST -> work("Check your home connection and start a fresh request.", run = {
                phone("approve-" + peer.name.lowercase(), request)
            }) { complete(it) }
            Page.RETRY -> finishLink()
            Page.BACKUP, Page.RECOVER -> try {
                if (page == Page.BACKUP) save.launch("Heim-Recovery.ahk") else open.launch(arrayOf("*/*"))
            } catch (_: Exception) {
                display(Page.FAILED, "A system file picker is required to use a recovery kit.")
            }
            Page.CODE -> {
                if (input != code.takeLast(8)) {
                    message = "Check the last eight characters."
                    return
                }
                work("Could not confirm activation. Keep both parts and retry on your home network.", Page.CODE, {
                    phone("activate", "$file\n$code")
                }) {
                    file = ""
                    code = ""
                    display(Page.DONE, "Recovery is active. Keep the file and code separate. Any earlier kit can no longer restore ownership.")
                }
            }
            Page.INPUT -> work("Check the code and use the original owner app.", Page.INPUT, {
                phone("inspect", "$file\n$input")
            }) {
                code = input
                display(Page.REPLACE, it)
            }
            Page.REPLACE -> work("Check the home connection and that this kit is still active. Open the same kit on this phone to retry.", Page.RECOVER, {
                phone("restore", "$file\n$code")
                ""
            }) {
                file = ""
                code = ""
                setResult(RESULT_OK)
                display(Page.DONE, "Ownership restored. Review your computers, reconnect phone apps and save a new kit.")
            }
            Page.DONE, Page.FAILED -> finish()
            Page.BUSY -> Unit
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mode = intent.action
        if (HomePeer.identify(packageName) == null || HomePeer.identify(callingPackage) == null ||
            !allowed(packageName, callingPackage, trusted(this, peer), mode) ||
            savedInstanceState != null
        ) {
            finish()
            return
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        window.setHideOverlayWindows(true)
        window.decorView.filterTouchesWhenObscured = true
        setContent {
            val isDark = dark(isSystemInDarkTheme())
            SideEffect {
                val color = if (isDark) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                window.statusBarColor = color
                window.navigationBarColor = color
                val mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                window.insetsController?.setSystemBarsAppearance(if (isDark) 0 else mask, mask)
            }
            BackHandler(enabled = page == Page.BUSY) {}
            BackHandler(enabled = page == Page.REQUEST) { decline() }
            AtlifyEinkTheme(darkOverride = isDark) {
                HomeStep(page, peer.name, message, code, ::submit, ::decline, ::discard)
            }
        }
        when (mode) {
            "locate" -> work("Set up your home in Heim first.", run = { phone("locator", "") }) { complete(it) }
            "review" -> {
                request = intent.getStringExtra(VALUE).orEmpty()
                work("This request is invalid or expired.", run = { phone("review-" + peer.name.lowercase(), request) }) {
                    display(Page.REQUEST, it)
                }
            }
            "link" -> if (pending.contains("group")) display(Page.RETRY, "Finish an earlier request or discard it.")
                      else askPeer("locate")
            "backup" -> display(Page.BACKUP)
            "recover" -> display(Page.RECOVER)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        code = ""
        file = ""
        super.onDestroy()
    }
}
