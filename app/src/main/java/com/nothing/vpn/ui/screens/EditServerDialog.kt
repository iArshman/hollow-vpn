package com.nothing.vpn.ui.screens

import androidx.compose.foundation.border
import com.nothing.vpn.ui.components.NothingIcons
import com.nothing.vpn.ui.theme.NothingStroke
import com.nothing.vpn.ui.theme.NothingLine2
import com.nothing.vpn.ui.components.NothingAlertKind
import com.nothing.vpn.ui.components.NothingAlert
import com.nothing.vpn.ui.theme.NothingMonoFamily
import com.nothing.vpn.ui.theme.NothingDisplayInk
import com.nothing.vpn.ui.components.NothingPrimaryButton
import com.nothing.vpn.ui.components.nothingFieldColors
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nothing.vpn.data.LinkEditor
import com.nothing.vpn.data.ServerEntity
import com.nothing.vpn.ui.theme.NothingDialog
import com.nothing.vpn.ui.theme.NothingInk
import com.nothing.vpn.ui.theme.NothingInkMuted
import com.nothing.vpn.ui.theme.NothingInkSecondary
import com.nothing.vpn.ui.theme.NothingRadius
import com.nothing.vpn.ui.theme.NothingSpace
import com.nothing.vpn.ui.theme.NothingText

@Composable
fun EditServerDialog(
    server: ServerEntity,
    onDismiss: () -> Unit,
    onSave: (newLink: String) -> String?
) {
    val fromSubscription = server.subscriptionUrl.isNotBlank()
    val model = remember(server.id, server.shareUri) { LinkEditor.parse(server.shareUri) }
    if (model == null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            modifier = Modifier.border(NothingStroke.Hairline, NothingLine2, NothingDialog.Shape),
            containerColor = NothingDialog.containerColor,
            shape = NothingDialog.Shape,
            title = { Text("Can't edit this server", style = NothingText.Heading, color = NothingDisplayInk) },
            text = {
                Text(
                    "The editor can't read this link. Delete it and add it again.",
                    style = NothingText.Small,
                    color = NothingInk
                )
            },
            confirmButton = {
                TextButton(onClick = onDismiss) { Text("CLOSE", style = NothingText.ButtonSmall, color = NothingInk) }
            }
        )
        return
    }

    val labels = LinkEditor.labels(model.protocol)
    var name by remember { mutableStateOf(model.name) }
    var host by remember { mutableStateOf(model.host) }
    var port by remember { mutableStateOf(model.port) }
    var user by remember { mutableStateOf(model.user) }
    var pass by remember { mutableStateOf(model.pass) }
    val params = remember { mutableStateListOf<Pair<String, String>>().apply { addAll(model.params) } }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.border(NothingStroke.Hairline, NothingLine2, NothingDialog.Shape),
        containerColor = NothingDialog.containerColor,
        shape = NothingDialog.Shape,
        title = { Text("Edit server", style = NothingText.Heading, color = NothingDisplayInk) },
        text = {
            Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState())) {
                Text(
                    LinkEditor.describeProtocol(model.protocol),
                    style = NothingText.Small,
                    color = NothingInkSecondary,
                    modifier = Modifier.padding(bottom = NothingSpace.Md)
                )
                LabeledField("Name", name) { name = it; error = null }
                LabeledField("Server", host) { host = it; error = null }
                LabeledField(
                    "Port", port,
                    keyboard = if (model.protocol == "hysteria2") KeyboardOptions.Default
                    else KeyboardOptions(keyboardType = KeyboardType.Number)
                ) { port = it; error = null }
                LabeledField(labels.user, user) { user = it; error = null }
                labels.pass?.let { label -> LabeledField(label, pass) { v -> pass = v; error = null } }

                Text(
                    LinkEditor.paramsTitle(model.protocol),
                    style = NothingText.SmallMedium,
                    color = NothingInk,
                    modifier = Modifier.padding(top = NothingSpace.Sm, bottom = NothingSpace.Sm)
                )
                params.forEachIndexed { i, (k, v) ->
                    Row(
                        modifier = Modifier.padding(bottom = NothingSpace.Sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NothingField(
                            value = k,
                            onValueChange = { params[i] = it to v; error = null },
                            modifier = Modifier.weight(0.42f),
                            placeholder = "name"
                        )
                        Spacer(Modifier.width(NothingSpace.Sm))
                        NothingField(
                            value = v,
                            onValueChange = { params[i] = k to it; error = null },
                            modifier = Modifier.weight(0.58f),
                            placeholder = "value"
                        )
                        IconButton(onClick = { params.removeAt(i); error = null }) {
                            Icon(NothingIcons.Delete, contentDescription = "Remove", tint = NothingInkSecondary)
                        }
                    }
                }
                TextButton(onClick = { params += ("" to "") }) {
                    Text("ADD PARAMETER", style = NothingText.ButtonSmall, color = NothingInk)
                }

                if (fromSubscription) {
                    Text(
                        "This server comes from a subscription. Once edited it is no longer updated by it, and the next subscription update adds the original again.",
                        style = NothingText.Caption,
                        color = NothingInkSecondary,
                        modifier = Modifier.padding(top = NothingSpace.Md)
                    )
                }
                error?.let {
                    NothingAlert(
                        kind = NothingAlertKind.Error,
                        text = it,
                        modifier = Modifier.padding(top = NothingSpace.Md)
                    )
                }
                Spacer(Modifier.height(NothingSpace.Xs))
            }
        },
        confirmButton = {
            NothingPrimaryButton(onClick = {
                val (link, err) = LinkEditor.finish(
                    model.copy(
                        name = name, host = host, port = port, user = user, pass = pass,
                        params = params.toList()
                    )
                )
                error = err ?: link?.let { onSave(it) }
            }) { Text("SAVE", style = NothingText.ButtonSmall) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", style = NothingText.ButtonSmall, color = NothingInk) }
        }
    )
}

@Composable
private fun LabeledField(
    label: String,
    value: String,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    onChange: (String) -> Unit
) {
    Text(
        label,
        style = NothingText.Caption,
        color = NothingInkSecondary,
        modifier = Modifier.padding(bottom = NothingSpace.Xs)
    )
    NothingField(value = value, onValueChange = onChange, keyboardOptions = keyboard)
    Spacer(Modifier.height(NothingSpace.Md))
}

@Composable
internal fun NothingField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    placeholder: String? = null,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder?.let { p ->
            { Text(p, color = NothingInkMuted, fontFamily = NothingMonoFamily) }
        },
        isError = isError,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        trailingIcon = trailingIcon,
        colors = nothingFieldColors(),
        shape = RoundedCornerShape(NothingRadius.Md)
    )
}
