package com.nothing.vpn.ui.screens

import androidx.compose.foundation.border
import com.nothing.vpn.ui.components.NothingIcons
import com.nothing.vpn.ui.components.NothingAlertKind
import com.nothing.vpn.ui.components.NothingAlert
import com.nothing.vpn.ui.theme.NothingLine2
import com.nothing.vpn.ui.theme.NothingDisplayInk
import com.nothing.vpn.ui.components.NothingPrimaryButton
import com.nothing.vpn.ui.components.nothingFieldColors
import com.nothing.vpn.ui.theme.NothingDialog
import com.nothing.vpn.ui.theme.NothingText
import com.nothing.vpn.ui.theme.NothingRadius
import com.nothing.vpn.ui.theme.NothingStroke
import com.nothing.vpn.ui.theme.NothingSpace
import com.nothing.vpn.ui.theme.NothingSizes
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.nothing.vpn.data.AppSettingsState
import com.nothing.vpn.ui.AddServerRequest
import com.nothing.vpn.ui.components.NothingTopSquareButton
import com.nothing.vpn.ui.components.QrScanDialog
import com.nothing.vpn.ui.theme.NothingInk
import com.nothing.vpn.ui.theme.NothingInkMuted
import com.nothing.vpn.ui.theme.NothingOnCanvas
import com.nothing.vpn.ui.theme.NothingSurface
import com.nothing.vpn.ui.theme.NothingTopBtnBorder
import com.nothing.vpn.ui.theme.NothingTopBtnFill

typealias ManualServerSubmit = (
    countryName: String,
    host: String,
    port: Int,
    protocol: String,
    transport: String,
    uuid: String,
    sni: String,
    rawJson: String,
    publicKey: String,
    shortId: String,
    wsPath: String,
    wsHost: String,
    grpcServiceName: String
) -> Unit

class AddServerActions(
    val settings: AppSettingsState,
    val request: AddServerRequest?,
    val onConsumeRequest: () -> Unit,
    val onUpdateSettings: ((AppSettingsState) -> AppSettingsState) -> Unit,
    val onAddSubscription: (String) -> Unit,
    val onImportText: (String) -> Unit,
    val onAddManualServer: ManualServerSubmit,
    val onShowMessage: (String) -> Unit
)

@Stable
class AddServerState {
    var menuOpen by mutableStateOf(false)
    var showSubscription by mutableStateOf(false)
    var showManual by mutableStateOf(false)
    var showScanner by mutableStateOf(false)
}

@Composable
fun rememberAddServerState(): AddServerState = remember { AddServerState() }

private fun routeIncoming(raw: String, actions: AddServerActions) {
    val t = raw.trim()
    val singleUrl = t.isNotEmpty() && t.none { it.isWhitespace() } &&
        (t.startsWith("http://", ignoreCase = true) || t.startsWith("https://", ignoreCase = true))
    if (singleUrl) actions.onAddSubscription(t) else actions.onImportText(raw)
}

@Composable
fun AddServerButton(
    state: AddServerState,
    actions: AddServerActions,
    modifier: Modifier = Modifier,
    containerColor: Color = NothingTopBtnFill,
    contentColor: Color = NothingOnCanvas,
    borderColor: Color? = NothingTopBtnBorder,
    testTag: String = "country_add"
) {
    val context = LocalContext.current

    val fileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (text.isNullOrBlank()) actions.onShowMessage("Couldn't read that file") else routeIncoming(text, actions)
        }
    }

    Box(modifier = modifier) {
        NothingTopSquareButton(
            containerColor = containerColor,
            contentColor = contentColor,
            borderColor = borderColor,
            contentDescription = "Add server",
            onClick = { state.menuOpen = true },
            modifier = Modifier.testTag(testTag)
        ) { tint ->
            Icon(
                imageVector = NothingIcons.Add,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(NothingSizes.Icon)
            )
        }

        DropdownMenu(
            expanded = state.menuOpen,
            onDismissRequest = { state.menuOpen = false },
            offset = DpOffset(x = 0.dp, y = 8.dp),
            containerColor = NothingSurface,
            shape = RoundedCornerShape(NothingRadius.Sm),
            border = BorderStroke(NothingStroke.Hairline, NothingLine2),
            modifier = Modifier.width(240.dp)
        ) {
            AddServerMenuItem(NothingIcons.QrScan, "Scan QR code", "menu_add_scan") {
                state.menuOpen = false
                state.showScanner = true
            }
            AddServerMenuItem(NothingIcons.Paste, "Paste from clipboard", "menu_add_paste") {
                state.menuOpen = false
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val pasted = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                routeIncoming(pasted, actions)
            }
            AddServerMenuItem(NothingIcons.FileOpen, "Import from file", "menu_add_file") {
                state.menuOpen = false
                fileLauncher.launch(arrayOf("*/*"))
            }
            AddServerMenuItem(NothingIcons.Edit, "Add manually", "menu_add_manual") {
                state.menuOpen = false
                state.showManual = true
            }
            AddServerMenuItem(NothingIcons.Link, "Add subscription link", "menu_add_subscription") {
                state.menuOpen = false
                state.showSubscription = true
            }
        }
    }
}

@Composable
private fun AddServerMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NothingSpace.Md),
                modifier = Modifier.padding(vertical = NothingSpace.Xxs)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = NothingInk,
                    modifier = Modifier.size(NothingSizes.IconSm)
                )
                Text(text = label, style = NothingText.Data, color = NothingInk)
            }
        },
        onClick = onClick,
        modifier = Modifier.testTag(tag)
    )
}

@Composable
fun AddServerOverlays(
    state: AddServerState,
    actions: AddServerActions,
    handleRequests: Boolean = true
) {
    LaunchedEffect(actions.request, handleRequests) {
        if (!handleRequests) return@LaunchedEffect
        when (actions.request) {
            AddServerRequest.MENU -> state.menuOpen = true
            AddServerRequest.SUBSCRIPTION -> state.showSubscription = true
            AddServerRequest.MANUAL -> state.showManual = true
            null -> return@LaunchedEffect
        }
        actions.onConsumeRequest()
    }

    if (state.showScanner) {
        QrScanDialog(
            onQrDecoded = { decoded ->
                state.showScanner = false
                routeIncoming(decoded, actions)
            },
            onDismiss = { state.showScanner = false }
        )
    }

    if (state.showSubscription) {
        AddSubscriptionDialog(
            onAdd = { url ->
                state.showSubscription = false
                actions.onAddSubscription(url)
            },
            onDismiss = { state.showSubscription = false }
        )
    }

    if (state.showManual) {
        AddManualServerDialog(
            onAdd = { raw ->
                state.showManual = false
                routeIncoming(raw, actions)
            },
            onDismiss = { state.showManual = false }
        )
    }
}

@Composable
private fun AddSubscriptionDialog(
    onAdd: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.border(NothingStroke.Hairline, NothingLine2, NothingDialog.Shape),
        containerColor = NothingDialog.containerColor,
        shape = NothingDialog.Shape,
        title = { Text("Add subscription link", style = NothingText.Heading, color = NothingDisplayInk) },
        text = {
            Column {
                Text(
                    "Servers from this URL are added now and when you update subscriptions.",
                    style = NothingText.Small,
                    color = NothingInk
                )
                Spacer(Modifier.height(NothingSpace.Md))
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    singleLine = true,
                    textStyle = NothingText.Data,
                    placeholder = { Text("https://…", style = NothingText.Data, color = NothingInkMuted) },
                    shape = RoundedCornerShape(NothingRadius.Md),
                    colors = nothingFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("subscription_url_input")
                )
            }
        },
        confirmButton = {
            NothingPrimaryButton(
                onClick = { if (url.isNotBlank()) onAdd(url.trim()) },
                modifier = Modifier.testTag("btn_add_and_fetch")
            ) {
                Text("ADD", style = NothingText.ButtonSmall)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", style = NothingText.ButtonSmall, color = NothingInk) }
        }
    )
}

@Composable
private fun AddManualServerDialog(
    onAdd: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    var bad by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.border(NothingStroke.Hairline, NothingLine2, NothingDialog.Shape),
        containerColor = NothingDialog.containerColor,
        shape = NothingDialog.Shape,
        title = { Text("Add manually", style = NothingText.Heading, color = NothingDisplayInk) },
        text = {
            Column {
                Text(
                    "Paste a WireGuard .conf or a vless://, trojan://, ss://, vmess://, hysteria2://, tuic://, wireguard://, socks5:// or http://host:port link (one per line).",
                    style = NothingText.Small,
                    color = NothingInk
                )
                Spacer(Modifier.height(NothingSpace.Md))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it; bad = false },
                    singleLine = false,
                    minLines = 3,
                    maxLines = 8,
                    textStyle = NothingText.Data,
                    shape = RoundedCornerShape(NothingRadius.Md),
                    colors = nothingFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("manual_links_field")
                )
                if (bad) {
                    NothingAlert(
                        kind = NothingAlertKind.Error,
                        text = "No valid link found.",
                        modifier = Modifier.padding(top = NothingSpace.Sm)
                    )
                }
            }
        },
        confirmButton = {
            NothingPrimaryButton(onClick = { if (text.isBlank()) bad = true else onAdd(text) }) {
                Text("ADD", style = NothingText.ButtonSmall)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", style = NothingText.ButtonSmall, color = NothingInk) }
        }
    )
}
