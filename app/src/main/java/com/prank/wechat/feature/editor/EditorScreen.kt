package com.prank.wechat.feature.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prank.wechat.core.model.*

/** 编辑器主屏：会话元信息 + 消息列表管理 + 添加消息面板 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    vm: EditorViewModel,
    onPreview: () -> Unit,
    onBack: () -> Unit
) {
    val session by vm.session.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("编辑对话") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(onClick = { vm.saveSession(); onPreview() }) {
                        Text("预览")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "添加消息")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // ── 会话设置区 ──
            item { SessionSettingsCard(session = session, vm = vm) }

            // ── 消息列表 ──
            item {
                Text(
                    "消息列表",
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            itemsIndexed(session.messages, key = { _, m -> m.id }) { idx, message ->
                MessageEditRow(
                    message = message,
                    isFirst = idx == 0,
                    isLast = idx == session.messages.lastIndex,
                    onMoveUp = { vm.moveMessageUp(message.id) },
                    onMoveDown = { vm.moveMessageDown(message.id) },
                    onDelete = { vm.deleteMessage(message.id) },
                    onEditText = { newContent -> vm.updateTextContent(message.id, newContent) }
                )
            }
        }
    }

    if (showAddSheet) {
        AddMessageSheet(
            vm = vm,
            onDismiss = { showAddSheet = false }
        )
    }
}

@Composable
private fun SessionSettingsCard(session: ChatSession, vm: EditorViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("会话设置", fontWeight = FontWeight.Bold, fontSize = 15.sp)

            LabeledTextField("对方昵称", session.title) { vm.setTitle(it) }
            LabeledTextField("状态栏时间（如 19:01）", session.statusBarTime) { vm.setStatusBarTime(it) }

            // 主题切换
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("主题：", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ThemeToggleButton(
                    selected = session.themeMode == ChatThemeMode.LIGHT,
                    label = "白天",
                    onClick = { vm.setTheme(ChatThemeMode.LIGHT) }
                )
                ThemeToggleButton(
                    selected = session.themeMode == ChatThemeMode.DARK,
                    label = "黑夜",
                    onClick = { vm.setTheme(ChatThemeMode.DARK) }
                )
            }

            // 底栏开关
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("显示底部输入栏", modifier = Modifier.weight(1f), fontSize = 13.sp)
                Switch(
                    checked = session.showBottomBar,
                    onCheckedChange = { vm.setShowBottomBar(it) }
                )
            }
        }
    }
}

@Composable
private fun ThemeToggleButton(selected: Boolean, label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 13.sp)
    }
}

@Composable
private fun LabeledTextField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

@Composable
private fun MessageEditRow(
    message: ChatMessage,
    isFirst: Boolean,
    isLast: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onEditText: (String) -> Unit
) {
    var editMode by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // 消息类型标签
                Text(
                    text = message.typeLabel(),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(2.dp))
                if (editMode && message is ChatMessage.Text) {
                    var draft by remember { mutableStateOf(message.content) }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            IconButton(onClick = { onEditText(draft); editMode = false }) {
                                Icon(Icons.Default.Check, contentDescription = "确认")
                            }
                        }
                    )
                } else {
                    Text(
                        text = message.previewText(),
                        fontSize = 14.sp,
                        maxLines = 3
                    )
                }
            }

            // 操作按钮组
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (message is ChatMessage.Text) {
                    IconButton(onClick = { editMode = !editMode }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑", modifier = Modifier.size(18.dp))
                    }
                }
                IconButton(onClick = onMoveUp, enabled = !isFirst, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "上移", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onMoveDown, enabled = !isLast, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "下移", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

private fun ChatMessage.typeLabel() = when (this) {
    is ChatMessage.Text -> if (side == MessageSide.SELF) "【文本·己方】" else "【文本·对方】"
    is ChatMessage.Image -> if (side == MessageSide.SELF) "【图片·己方】" else "【图片·对方】"
    is ChatMessage.Voice -> if (side == MessageSide.SELF) "【语音·己方】" else "【语音·对方】"
    is ChatMessage.Timestamp -> "【时间分隔】"
    is ChatMessage.SystemNotice -> "【系统通知】"
    is ChatMessage.RedPacket -> if (side == MessageSide.SELF) "【红包·己方】" else "【红包·对方】"
}

private fun ChatMessage.previewText() = when (this) {
    is ChatMessage.Text -> content
    is ChatMessage.Image -> if (uri.isBlank()) "[图片占位]" else "[图片] $uri"
    is ChatMessage.Voice -> "语音 ${durationSeconds}秒"
    is ChatMessage.Timestamp -> label
    is ChatMessage.SystemNotice -> text
    is ChatMessage.RedPacket -> "「$blessing」 $coverTitle · ${status.label()}"
}

private fun RedPacketStatus.label() = when (this) {
    RedPacketStatus.UNOPENED -> "未领取"
    RedPacketStatus.OPENED -> "已领取"
    RedPacketStatus.EXPIRED -> "已过期"
}

// ────────────────── 添加消息底部弹窗 ──────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMessageSheet(vm: EditorViewModel, onDismiss: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text("添加消息", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))

            val tabs = listOf("文本", "红包", "时间", "语音", "系统")
            ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
                tabs.forEachIndexed { i, title ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(title) })
                }
            }

            Spacer(Modifier.height(12.dp))

            when (tab) {
                0 -> AddTextTab(vm = vm, onDone = onDismiss)
                1 -> AddRedPacketTab(vm = vm, onDone = onDismiss)
                2 -> AddTimestampTab(vm = vm, onDone = onDismiss)
                3 -> AddVoiceTab(vm = vm, onDone = onDismiss)
                4 -> AddSystemTab(vm = vm, onDone = onDismiss)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SideSelector(side: MessageSide, onSideChange: (MessageSide) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("发送方：", fontSize = 13.sp)
        FilterChip(
            selected = side == MessageSide.SELF,
            onClick = { onSideChange(MessageSide.SELF) },
            label = { Text("己方") }
        )
        FilterChip(
            selected = side == MessageSide.OTHER,
            onClick = { onSideChange(MessageSide.OTHER) },
            label = { Text("对方") }
        )
    }
}

@Composable
private fun AddTextTab(vm: EditorViewModel, onDone: () -> Unit) {
    var content by remember { mutableStateOf("") }
    var side by remember { mutableStateOf(MessageSide.SELF) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SideSelector(side) { side = it }
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("消息内容") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        Button(
            onClick = { if (content.isNotBlank()) { vm.addText(content, side); onDone() } },
            modifier = Modifier.fillMaxWidth()
        ) { Text("添加") }
    }
}

@Composable
private fun AddRedPacketTab(vm: EditorViewModel, onDone: () -> Unit) {
    var blessing by remember { mutableStateOf("恭喜发财，大吉大利") }
    var coverTitle by remember { mutableStateOf("微信红包") }
    var displayAmount by remember { mutableStateOf("8.88 元") }
    var status by remember { mutableStateOf(RedPacketStatus.UNOPENED) }
    var side by remember { mutableStateOf(MessageSide.SELF) }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SideSelector(side) { side = it }
        OutlinedTextField(
            value = blessing,
            onValueChange = { blessing = it },
            label = { Text("祝福语") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = coverTitle,
            onValueChange = { coverTitle = it },
            label = { Text("卡片标题") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = displayAmount,
            onValueChange = { displayAmount = it },
            label = { Text("展示金额（留空不显示）") },
            modifier = Modifier.fillMaxWidth()
        )
        // 状态选择
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RedPacketStatus.entries.forEach { s ->
                FilterChip(
                    selected = status == s,
                    onClick = { status = s },
                    label = { Text(s.label()) }
                )
            }
        }
        Button(
            onClick = {
                vm.addRedPacket(
                    blessing = blessing,
                    coverTitle = coverTitle,
                    status = status,
                    displayAmount = displayAmount.ifBlank { null },
                    side = side
                )
                onDone()
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("添加红包") }
    }
}

@Composable
private fun AddTimestampTab(vm: EditorViewModel, onDone: () -> Unit) {
    var label by remember { mutableStateOf("12:00") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("时间文字（如 12:00 / 昨天）") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { vm.addTimestamp(label); onDone() },
            modifier = Modifier.fillMaxWidth()
        ) { Text("添加") }
    }
}

@Composable
private fun AddVoiceTab(vm: EditorViewModel, onDone: () -> Unit) {
    var seconds by remember { mutableStateOf("3") }
    var side by remember { mutableStateOf(MessageSide.SELF) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SideSelector(side) { side = it }
        OutlinedTextField(
            value = seconds,
            onValueChange = { seconds = it.filter { c -> c.isDigit() } },
            label = { Text("语音时长（秒）") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { vm.addVoice(seconds.toIntOrNull() ?: 3, side); onDone() },
            modifier = Modifier.fillMaxWidth()
        ) { Text("添加") }
    }
}

@Composable
private fun AddSystemTab(vm: EditorViewModel, onDone: () -> Unit) {
    var text by remember { mutableStateOf("对方撤回了一条消息") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("系统通知内容") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { vm.addSystemNotice(text); onDone() },
            modifier = Modifier.fillMaxWidth()
        ) { Text("添加") }
    }
}
