package com.nothing.vpn.ui.screens

import com.nothing.vpn.ui.theme.NothingLine2
import com.nothing.vpn.ui.components.NothingDottedDivider
import com.nothing.vpn.ui.components.NothingIcons
import com.nothing.vpn.ui.theme.NothingOnInvertedSurface
import com.nothing.vpn.ui.theme.NothingMonoFamily
import com.nothing.vpn.ui.theme.NothingInvertedSurface
import com.nothing.vpn.ui.components.nothingFieldColors
import com.nothing.vpn.ui.theme.NothingText
import android.content.ClipData
import com.nothing.vpn.ui.theme.NothingSansFamily
import com.nothing.vpn.ui.theme.NothingTracking
import com.nothing.vpn.ui.theme.NothingLineHeight
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nothing.vpn.BuildConfig
import com.nothing.vpn.data.AppLinks
import com.nothing.vpn.data.ServerEntity
import com.nothing.vpn.ui.components.NothingBrandShieldLogo
import com.nothing.vpn.ui.theme.DotoDisplayFamily
import com.nothing.vpn.ui.theme.NothingCream
import com.nothing.vpn.ui.theme.NothingCreamDivider
import com.nothing.vpn.ui.theme.NothingCreamSurface
import com.nothing.vpn.ui.theme.NothingDialog
import com.nothing.vpn.ui.theme.NothingInk
import com.nothing.vpn.ui.theme.NothingInkSecondary
import com.nothing.vpn.ui.theme.NothingModalSheet
import com.nothing.vpn.ui.theme.NothingRadius
import com.nothing.vpn.ui.theme.NothingScreenPadding
import com.nothing.vpn.ui.theme.NothingSizes
import com.nothing.vpn.ui.theme.NothingSpace
import com.nothing.vpn.ui.theme.NothingStroke
import com.nothing.vpn.ui.theme.NothingType
import com.nothing.vpn.ui.theme.NothingBorder
import com.nothing.vpn.ui.theme.NothingSurface
import com.nothing.vpn.ui.theme.NothingSurfaceElevated

data class SettingChoiceOption(
    val value: String,
    val subtitle: String,
    val label: String = value
)

internal val UPDATE_INTERVAL_OPTIONS = listOf(
    SettingChoiceOption("15 min", "Checks often — best if servers drop frequently", "Every 15 min"),
    SettingChoiceOption("30 min", "Checks twice an hour for faster servers", "Every 30 min"),
    SettingChoiceOption("1 hour", "Balanced speed and battery usage", "Every 1 hour (Recommended)"),
    SettingChoiceOption("6 hours", "Light background usage to save battery", "Every 6 hours"),
    SettingChoiceOption("12 hours", "Checks twice a day", "Every 12 hours"),
    SettingChoiceOption("24 hours", "Checks once a day", "Once a day")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingOptionPickerDialog(
    title: String,
    options: List<SettingChoiceOption>,
    selectedValue: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    NothingModalSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = NothingScreenPadding)
                .padding(bottom = NothingSpace.Xxl)
        ) {
            Text(
                text = title,
                style = NothingText.Heading,
                color = NothingInk
            )

            Spacer(modifier = Modifier.height(NothingSpace.Lg))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(NothingSpace.Sm)
            ) {
                options.forEach { option ->
                    val isSelected = option.value == selectedValue
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(NothingRadius.Md))
                            .clickable(role = Role.RadioButton) { onSelect(option.value) },
                        shape = RoundedCornerShape(NothingRadius.Md),
                        color = if (isSelected) NothingInk else NothingSurface,
                        border = if (isSelected) null else BorderStroke(NothingStroke.Hairline, NothingBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = NothingSpace.Md, vertical = NothingSpace.Md),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelect(option.value) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = NothingInvertedSurface,
                                    unselectedColor = NothingInkSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(NothingSpace.Sm))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) NothingCream else NothingInk
                                )
                                Spacer(modifier = Modifier.height(NothingSpace.Xxs))
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) {
                                        NothingCream.copy(alpha = 0.72f)
                                    } else {
                                        NothingInkSecondary
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(NothingSpace.Lg))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(NothingRadius.Md),
                border = BorderStroke(NothingStroke.Hairline, NothingBorder),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NothingSurface,
                    contentColor = NothingInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(NothingSizes.Button)
            ) {
                Text("Close", fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun RawXrayJsonEditorDialog(
    server: ServerEntity,
    onDismiss: () -> Unit,
    onSaveJson: (String) -> Unit
) {
    var jsonText by remember(server) { mutableStateOf(server.rawConfigJson) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.border(NothingStroke.Hairline, NothingLine2, NothingDialog.Shape),
        containerColor = NothingDialog.containerColor,
        shape = NothingDialog.Shape,
        title = {
            Text(
                text = "${server.countryName} · Raw Config",
                style = NothingText.Heading,
                color = NothingInk
            )
        },
        text = {
            OutlinedTextField(
                value = jsonText,
                onValueChange = { jsonText = it },
                textStyle = TextStyle(
                    fontFamily = NothingSansFamily,
                    fontSize = NothingType.Small,
                    lineHeight = NothingLineHeight.Small,
                    letterSpacing = NothingTracking.Small,
                    color = NothingInk
                ),
                colors = nothingFieldColors(),
                shape = RoundedCornerShape(NothingRadius.Md),
                minLines = 10,
                maxLines = 15,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSaveJson(jsonText) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NothingInk,
                    contentColor = NothingCream
                )
            ) {
                Text("Save Config")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = NothingInk)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AboutNothingSheet(
    onCopyBuildInfo: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val versionSummary = "Nothing VPN v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}) · ${BuildConfig.APPLICATION_ID}"

    NothingModalSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = NothingScreenPadding)
                .padding(bottom = NothingSpace.Xxl)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(NothingRadius.Xl),
                color = NothingSurface,
                border = BorderStroke(NothingStroke.Hairline, NothingBorder)
            ) {
                val sheetRingInk = NothingInk
                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val center = Offset(size.width * 0.88f, size.height * 0.25f)
                        drawCircle(
                            color = sheetRingInk.copy(alpha = 0.16f),
                            radius = 68.dp.toPx(),
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = sheetRingInk.copy(alpha = 0.08f),
                            radius = 104.dp.toPx(),
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(NothingSpace.Xl)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(NothingSpace.Lg)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(NothingSizes.Field)
                                    .clip(RoundedCornerShape(NothingRadius.Md))
                                    .background(NothingSurfaceElevated)
                                    .border(NothingStroke.Hairline, NothingBorder, RoundedCornerShape(NothingRadius.Md)),
                                contentAlignment = Alignment.Center
                            ) {
                                NothingBrandShieldLogo(
                                    backgroundColor = NothingSurfaceElevated,
                                    strokeColor = NothingInk,
                                    modifier = Modifier.size(NothingSizes.IconLg)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "NOTHING VPN",
                                    fontFamily = DotoDisplayFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = NothingType.Headline,
                                    lineHeight = NothingLineHeight.Headline,
                                    letterSpacing = NothingTracking.Headline,
                                    color = NothingInk
                                )
                                Text(
                                    text = "Stealth Xray Multi-Protocol Tunnel",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = NothingType.Small),
                                    color = NothingInkSecondary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(NothingRadius.Pill),
                                color = NothingInvertedSurface
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME}",
                                    style = NothingText.Label,
                                    color = NothingOnInvertedSurface,
                                    modifier = Modifier.padding(horizontal = NothingSpace.Md, vertical = NothingSpace.Xs)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(NothingSpace.Lg))

                        Text(
                            text = "Built for fast, resilient encrypted routing across VLESS Reality, VMess, Trojan, Shadowsocks, and Hysteria2 with zero tracking and strict local control.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = NothingType.Body,
                                letterSpacing = NothingTracking.Body,
                                lineHeight = NothingLineHeight.Body
                            ),
                            color = NothingInkSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(NothingSpace.Lg))

            Text(
                text = "ARCHITECTURE & PRIVACY",
                style = NothingText.Section,
                color = NothingInkSecondary
            )
            Spacer(modifier = Modifier.height(NothingSpace.Md))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(NothingRadius.Lg),
                color = NothingCreamSurface,
                border = BorderStroke(NothingStroke.Hairline, NothingCreamDivider)
            ) {
                Column(modifier = Modifier.padding(NothingSpace.Lg)) {
                    AboutFeatureRow(
                        icon = NothingIcons.Shield,
                        title = "Xray-core Tunnel Engine",
                        detail = "Real Xray outbound latency verification & high-speed multi-transport routing"
                    )
                    NothingDottedDivider(modifier = Modifier.padding(vertical = NothingSpace.Md))
                    AboutFeatureRow(
                        icon = NothingIcons.Lock,
                        title = "Zero-Log Local State",
                        detail = "All servers, subscriptions, and routing preferences stay strictly on-device"
                    )
                    NothingDottedDivider(modifier = Modifier.padding(vertical = NothingSpace.Md))
                    AboutFeatureRow(
                        icon = NothingIcons.Dns,
                        title = "Encrypted DNS & Split Apps",
                        detail = "DoH DNS protection with per-app bypass and LAN routing controls"
                    )
                }
            }

            Spacer(modifier = Modifier.height(NothingSpace.Lg))

            Text(
                text = "BUILD METADATA",
                style = NothingText.Section,
                color = NothingInkSecondary
            )
            Spacer(modifier = Modifier.height(NothingSpace.Md))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(NothingRadius.Lg),
                color = NothingCreamSurface,
                border = BorderStroke(NothingStroke.Hairline, NothingCreamDivider)
            ) {
                Column(
                    modifier = Modifier.padding(NothingSpace.Lg),
                    verticalArrangement = Arrangement.spacedBy(NothingSpace.Sm)
                ) {
                    AboutMetaRow(label = "VERSION", value = "v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})")
                    AboutMetaRow(label = "PACKAGE", value = BuildConfig.APPLICATION_ID)
                    AboutMetaRow(label = "ANDROID SDK", value = "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                    AboutMetaRow(label = "REPOSITORY", value = AppLinks.REPO_DISPLAY)
                }
            }

            Spacer(modifier = Modifier.height(NothingSpace.Lg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(NothingSpace.Md)
            ) {
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Nothing VPN Build Info", versionSummary))
                        onCopyBuildInfo("Build info copied")
                    },
                    shape = RoundedCornerShape(NothingRadius.Md),
                    border = BorderStroke(NothingStroke.Hairline, NothingBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NothingInk),
                    modifier = Modifier
                        .weight(1f)
                        .height(NothingSizes.Button)
                ) {
                    Icon(
                        imageVector = NothingIcons.Copy,
                        contentDescription = null,
                        modifier = Modifier.size(NothingSizes.IconSm)
                    )
                    Spacer(Modifier.width(NothingSpace.Sm))
                    Text(
                        text = "Copy info",
                        fontSize = NothingType.Body,
                        lineHeight = NothingLineHeight.Body,
                        letterSpacing = NothingTracking.Body,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutFeatureRow(
    icon: ImageVector,
    title: String,
    detail: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(NothingSpace.Md)
    ) {
        Box(
            modifier = Modifier
                .size(NothingSizes.Chip)
                .clip(RoundedCornerShape(NothingRadius.Sm))
                .background(NothingSurfaceElevated)
                .border(NothingStroke.Hairline, NothingBorder, RoundedCornerShape(NothingRadius.Sm)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NothingInk,
                modifier = Modifier.size(NothingSizes.IconSm)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = NothingText.Body,
                color = NothingInk
            )
            Spacer(modifier = Modifier.height(NothingSpace.Xxs))
            Text(
                text = detail,
                style = NothingText.Small,
                color = NothingInkSecondary
            )
        }
    }
}

@Composable
private fun AboutMetaRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = NothingMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = NothingType.Micro,
            lineHeight = NothingLineHeight.Micro,
            letterSpacing = NothingTracking.Micro,
            color = NothingInkSecondary
        )
        Spacer(modifier = Modifier.width(NothingSpace.Md))
        Text(
            text = value,
            fontFamily = NothingSansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = NothingType.Small,
            lineHeight = NothingLineHeight.Small,
            letterSpacing = NothingTracking.Small,
            color = NothingInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
