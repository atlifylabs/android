package com.atlify.heim

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.atlify.eink.ui.EinkScreen
import com.atlify.eink.ui.LocalEinkPalette
import com.atlify.eink.ui.NavRow
import com.mudita.mmd.components.text.TextMMD

// The manager reviews the signed request. A package can request more
// than one scope, so the package name alone cannot describe consent.
internal fun requestedAccess(review: String): String =
    review.substringAfter('\n', "").trim()

@Composable
internal fun HomeStep(
    page: Page,
    peer: String,
    message: String,
    code: String,
    submit: (String) -> Unit,
    close: () -> Unit,
    discard: () -> Unit,
) = key(page) {
    val access = requestedAccess(message)
    val title = when (page) {
        Page.REQUEST -> "Connect $peer?"
        Page.BACKUP, Page.CODE -> "Recovery kit"
        Page.RECOVER, Page.INPUT -> "Restore access"
        Page.REPLACE -> "Replace owner?"
        else -> "Atlify Home"
    }
    val action = when (page) {
        Page.REQUEST -> if (access.isBlank()) "" else "Connect $peer"
        Page.RETRY -> "Resume setup"
        Page.BACKUP -> "Save encrypted file"
        Page.CODE -> "Activate kit"
        Page.RECOVER -> "Open recovery file"
        Page.INPUT -> "Check code"
        Page.REPLACE -> "Replace owner"
        Page.DONE, Page.FAILED -> "Done"
        Page.BUSY -> ""
    }
    val explanation = when (page) {
        Page.BUSY -> "Checking Heim…"
        Page.REQUEST -> if (access.isBlank()) {
            "Couldn’t verify access. Cancel and start a new request."
        } else {
            "$peer on this phone wants to use your home.\n\n$access"
        }
        Page.BACKUP -> "Save this file somewhere you can reach without this phone. Then write down a separate code. You need both to restore ownership and reconnect apps to their collections. Keep separate backups of your data."
        Page.CODE -> "File saved. Write this code down separately. It is shown only now. Activating replaces any previous kit."
        Page.RECOVER -> "Use the latest kit you activated in Heim. Connect to your home network. You’ll need the file and its separate code."
        Page.INPUT -> "Enter the 64 characters you wrote down with this kit."
        Page.REPLACE -> "Check this home before continuing. The old owner phone, its linked apps and pending requests will lose access. Approved computers stay connected. You’ll need a new kit."
        else -> message
    }
    var input by remember { mutableStateOf("") }
    val size = when (page) { Page.INPUT -> 64; Page.CODE -> 8; else -> 0 }
    val ink = LocalEinkPalette.current.ink
    EinkScreen(title = title, onBack = if (page == Page.BUSY) null else close) {
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (page == Page.REPLACE) TextMMD(message, style = MaterialTheme.typography.titleMedium)
                TextMMD(explanation, style = MaterialTheme.typography.bodyLarge)
                if (page == Page.REQUEST) TextMMD("Request · " + message.substringBefore('\n').substringAfter("· "), style = MaterialTheme.typography.bodyMedium)
                if (page == Page.CODE) {
                    TextMMD(code.chunked(16).joinToString("\n") { groupCode(it) },
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace))
                    TextMMD("Enter the last 8 characters to confirm.", style = MaterialTheme.typography.bodyMedium)
                }
                if (size > 0) {
                    BasicTextField(
                        value = input,
                        onValueChange = { input = codeDigits(it).take(size) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = ink, fontFamily = FontFamily.Monospace),
                        cursorBrush = SolidColor(ink),
                        modifier = Modifier.fillMaxWidth().border(2.dp, ink).padding(12.dp),
                    )
                    TextMMD("${input.length} of $size", style = MaterialTheme.typography.bodySmall)
                }
                if (page in listOf(Page.CODE, Page.INPUT, Page.RECOVER, Page.BACKUP) && message.isNotBlank()) {
                    TextMMD(message, style = MaterialTheme.typography.titleMedium)
                }
            }
            if (action.isNotEmpty() && input.length == size) NavRow(action, onClick = { submit(input) })
            if (page == Page.RETRY) NavRow("Discard request", onClick = discard)
            if (page !in listOf(Page.BUSY, Page.DONE, Page.FAILED)) {
                NavRow("Cancel", onClick = close)
            }
        }
    }
}
