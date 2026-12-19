package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MapsUgc
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ChatMessageEntity
import com.example.data.model.EditingTool
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.JontiLogoMark
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.JontiPrimaryGradient
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.NoticeAmberText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VividPurple
import com.example.ui.viewmodel.JontiUiState
import java.io.File

@Composable
fun ChatScreen(
    uiState: JontiUiState,
    messages: List<ChatMessageEntity>,
    onBack: () -> Unit,
    onOpenHistory: () -> Unit,
    onNewChat: () -> Unit,
    onPickPhoto: () -> Unit,
    onOpenTools: () -> Unit,
    onSelectTool: (EditingTool) -> Unit,
    onClearTool: () -> Unit,
    onRemoveAttachment: () -> Unit,
    onComposerChange: (String) -> Unit,
    onSend: () -> Unit,
    onInspectMessage: (ChatMessageEntity) -> Unit,
    onSavePhoto: (String) -> Unit,
    onSharePhoto: (String) -> Unit,
    onReusePhoto: (String) -> Unit,
    onCopyText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, uiState.isProcessing) {
        val targetIndex = messages.size + if (uiState.isProcessing) 0 else -1
        if (targetIndex >= 0) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricBlue.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.1f, size.height * 0.25f),
                        radius = size.maxDimension * 0.45f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(VividPurple.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.72f),
                        radius = size.maxDimension * 0.48f
                    )
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            // WhatsApp + Meta AI styled top header
            Surface(
                color = MidnightCanvas.copy(alpha = 0.94f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("chat_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        JontiLogoMark(size = 38.dp)
                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(
                                            if (uiState.requiresFirebaseSetup) NoticeAmberText else LuminousCyan,
                                            CircleShape
                                        )
                                )
                                Text(
                                    text = stringResource(R.string.chat_status_placeholder),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (uiState.requiresFirebaseSetup) NoticeAmberText else TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenHistory,
                            modifier = Modifier.testTag("chat_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = stringResource(R.string.cd_open_history),
                                tint = TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = onNewChat,
                            modifier = Modifier.testTag("chat_new_session_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MapsUgc,
                                contentDescription = stringResource(R.string.chat_new_session),
                                tint = LuminousCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (uiState.requiresFirebaseSetup) {
                        FirebaseNoticeBanner(
                            compact = true,
                            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(SubtleDivider)
                    )
                }
            }

            // Message Thread
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (messages.isEmpty() && !uiState.isProcessing) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .align(Alignment.Center),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        item {
                            ChatEmptyState(
                                onPickPhoto = onPickPhoto,
                                onSelectTool = onSelectTool
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                            .align(Alignment.Center),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            if (msg.isUser) {
                                UserChatBubble(
                                    message = msg,
                                    onInspectPhoto = { onInspectMessage(msg) }
                                )
                            } else {
                                AssistantChatBubble(
                                    message = msg,
                                    onInspectPhoto = { onInspectMessage(msg) },
                                    onSavePhoto = onSavePhoto,
                                    onSharePhoto = onSharePhoto,
                                    onReusePhoto = onReusePhoto,
                                    onCopyText = onCopyText
                                )
                            }
                        }
                        if (uiState.isProcessing) {
                            item(key = "processing_bubble") {
                                ProcessingChatBubble()
                            }
                        }
                    }
                }
            }

            // Bottom composer area respecting system navigation bars
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightCanvas.copy(alpha = 0.96f))
                    .border(width = 1.dp, color = SubtleDivider, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .navigationBarsPadding()
                    .padding(top = 8.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Quick horizontal studio tool chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditingTool.entries.forEach { tool ->
                        val selected = uiState.selectedTool == tool
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(
                                    if (selected) tool.accentColor.copy(alpha = 0.22f)
                                    else DeepSlateSurface
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) tool.accentColor else GlassBorder,
                                    shape = CircleShape
                                )
                                .clickable {
                                    if (selected) onClearTool() else onSelectTool(tool)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("tool_chip_${tool.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = tool.icon,
                                contentDescription = null,
                                tint = tool.accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = stringResource(tool.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) TextPrimary else TextSecondary
                            )
                        }
                    }
                }

                // Pending photo attachment dock
                AnimatedVisibility(visible = uiState.pendingPhoto != null) {
                    val photo = uiState.pendingPhoto
                    if (photo != null) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ElevatedSlate)
                                .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = File(photo.filePath),
                                contentDescription = stringResource(R.string.cd_photo_preview),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.chat_attached_label),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (photo.width > 0 && photo.height > 0) {
                                        "${photo.width} × ${photo.height} px"
                                    } else {
                                        "Gallery image attached"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LuminousCyan
                                )
                            }
                            IconButton(
                                onClick = onRemoveAttachment,
                                modifier = Modifier.testTag("remove_attachment_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.chat_remove_attachment),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // WhatsApp-style floating input row
                val canSend = !uiState.isProcessing &&
                    (uiState.composerText.isNotBlank() || uiState.pendingPhoto != null || uiState.selectedTool != null)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Input Pill container
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(26.dp))
                            .background(DeepSlateSurface)
                            .border(1.dp, GlassBorder, RoundedCornerShape(26.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        IconButton(
                            onClick = onPickPhoto,
                            modifier = Modifier.testTag("chat_attach_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = stringResource(R.string.cd_attach_photo),
                                tint = LuminousCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 12.dp, horizontal = 2.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (uiState.composerText.isEmpty()) {
                                Text(
                                    text = stringResource(
                                        if (uiState.pendingPhoto != null) R.string.chat_input_hint_with_photo
                                        else R.string.chat_input_hint
                                    ),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = uiState.composerText,
                                onValueChange = onComposerChange,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                                cursorBrush = SolidColor(LuminousCyan),
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("chat_input_field")
                            )
                        }

                        IconButton(
                            onClick = onOpenTools,
                            modifier = Modifier.testTag("chat_tools_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = stringResource(R.string.cd_open_tools),
                                tint = VividPurple,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Gradient Send button (48.dp x 48.dp)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (canSend) JontiPrimaryGradient
                                else SolidColor(ElevatedSlate)
                            )
                            .clickable(enabled = canSend) { onSend() }
                            .testTag("chat_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = stringResource(R.string.cd_send_message),
                            tint = if (canSend) TextPrimary else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
