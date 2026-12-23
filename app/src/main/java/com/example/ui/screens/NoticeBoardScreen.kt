package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.NoticeEntity
import com.example.ui.SbblUiState
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SbblBackHeader
import com.example.ui.components.SbblCard
import com.example.ui.components.ShimmerGoldButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.bounceClickScale
import com.example.ui.components.formatDateShort
import com.example.ui.theme.AiBlue
import com.example.ui.theme.AiBlueSoft
import com.example.ui.theme.BrandBlack
import com.example.ui.theme.BrandCanvas
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldBorder
import com.example.ui.theme.BrandGoldDark
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandLine
import com.example.ui.theme.BrandMuted
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenSoft
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedSoft

private val noticeCategories = listOf("General", "Fees", "Timing", "Discipline")

private fun noticeCategoryColors(category: String): Pair<Color, Color> = when (category) {
    "Fees" -> StatusRedSoft to StatusRed
    "Timing" -> AiBlueSoft to AiBlue
    "Discipline" -> BrandGoldSoft to BrandGoldDark
    else -> StatusGreenSoft to StatusGreen
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminNoticesScreen(
    state: SbblUiState,
    onPostNotice: (title: String, message: String, category: String, isPinned: Boolean) -> Unit,
    onTogglePin: (NoticeEntity) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var title by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("General") }
    var isPinned by rememberSaveable { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
            .imePadding()
    ) {
        SbblBackHeader(title = "Notice Board", onBack = onBack)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = (-24).dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                AnimatedEntrance(delayMillis = 40) {
                    SbblCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = BrandGoldDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Publish New Announcement", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Title") },
                            placeholder = { Text("Example: Sunday Timing Update") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notice_title_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = { Text("Announcement Message") },
                            placeholder = { Text("Write instructions or timing details for students...") },
                            minLines = 3,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notice_message_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            noticeCategories.forEach { cat ->
                                val selected = category == cat
                                val bg by animateColorAsState(
                                    targetValue = if (selected) BrandBlack else BrandCanvas,
                                    animationSpec = tween(200),
                                    label = "cat_bg"
                                )
                                val fg by animateColorAsState(
                                    targetValue = if (selected) BrandGold else BrandBlack,
                                    animationSpec = tween(200),
                                    label = "cat_fg"
                                )
                                Surface(
                                    color = bg,
                                    shape = RoundedCornerShape(99.dp),
                                    border = BorderStroke(1.dp, if (selected) BrandBlack else BrandLine),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .bounceClickScale(0.94f)
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable { category = cat }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            text = cat,
                                            color = fg,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { isPinned = !isPinned }
                        ) {
                            Checkbox(
                                checked = isPinned,
                                onCheckedChange = { isPinned = it },
                                colors = CheckboxDefaults.colors(checkedColor = BrandGold, checkmarkColor = BrandBlack)
                            )
                            Text("Pin to top of Student Home screen", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ShimmerGoldButton(
                            text = "Post Notice",
                            onClick = {
                                onPostNotice(title, message, category, isPinned)
                                if (title.trim().length >= 2 && message.trim().length >= 4) {
                                    title = ""
                                    message = ""
                                }
                            },
                            testTag = "post_notice_button",
                            leadingIcon = { Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                }
            }

            item {
                AnimatedEntrance(delayMillis = 100) {
                    Text(
                        "Published Notices (${state.notices.size})",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            if (state.notices.isEmpty()) {
                item {
                    AnimatedEntrance(delayMillis = 140) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Campaign,
                            title = "No notices posted yet",
                            message = "Publish timing changes, holiday updates, or discipline reminders. Students will see them instantly on their Home screen."
                        )
                    }
                }
            } else {
                items(state.notices, key = { it.id }) { notice ->
                    val (catBg, catFg) = noticeCategoryColors(notice.category)
                    Box(modifier = Modifier.animateItem()) {
                        SbblCard(
                            borderColor = if (notice.isPinned) BrandGoldBorder else BrandLine
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(notice.category, catFg, catBg)
                                if (notice.isPinned) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    StatusBadge("Pinned", BrandGoldDark, BrandGoldSoft)
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                IconButton(
                                    onClick = { onTogglePin(notice) },
                                    modifier = Modifier.bounceClickScale(0.9f)
                                ) {
                                    Icon(
                                        Icons.Rounded.PushPin,
                                        contentDescription = if (notice.isPinned) "Unpin notice" else "Pin notice",
                                        tint = if (notice.isPinned) BrandGoldDark else BrandMuted,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteNotice(notice.id) },
                                    modifier = Modifier.bounceClickScale(0.9f)
                                ) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Delete notice",
                                        tint = StatusRed,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(notice.title, style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(notice.message, style = MaterialTheme.typography.bodySmall, color = BrandBlack)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                formatDateShort(notice.createdAtMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PinnedNoticeBanner(
    notice: NoticeEntity,
    totalCount: Int,
    onClick: () -> Unit
) {
    val (catBg, catFg) = noticeCategoryColors(notice.category)
    SbblCard(
        borderColor = BrandGoldBorder,
        containerColor = Color(0xFFFFFDF4),
        onClick = onClick,
        modifier = Modifier.testTag("student_notice_banner")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BrandGoldSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = BrandGoldDark, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(notice.category, catFg, catBg)
                    if (totalCount > 1) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+$totalCount notices", style = MaterialTheme.typography.labelSmall, color = BrandMuted)
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    notice.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    notice.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = BrandGoldDark)
        }
    }
}

@Composable
fun StudentNoticesDialog(
    notices: List<NoticeEntity>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = BrandGoldDark)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Library Notices", style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(notices, key = { it.id }) { notice ->
                    val (catBg, catFg) = noticeCategoryColors(notice.category)
                    Surface(
                        color = BrandCanvas,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (notice.isPinned) BrandGoldBorder else BrandLine),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(notice.category, catFg, catBg)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    formatDateShort(notice.createdAtMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(notice.title, style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(notice.message, style = MaterialTheme.typography.bodySmall, color = BrandBlack)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = BrandBlack)
            }
        }
    )
}
