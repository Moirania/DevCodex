@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package ai.devcodex.agent.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.devcodex.agent.data.Message
import ai.devcodex.agent.data.ToolStatus

private val Mono = FontFamily.Monospace

// ============ 用户消息：rikkahub 式右侧主色气泡 ============
@Composable
fun UserBubble(msg: Message, nick: String = "我") {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // 随消息发送的图片缩略图（仅显示工作区内真实存在的文件）
            if (msg.imagePaths.isNotEmpty()) {
                val files = remember(msg.imagePaths) {
                    val root = runCatching { ai.devcodex.agent.tools.BuiltinTools.workspaceRoot().canonicalFile }.getOrNull()
                    if (root == null) emptyList() else msg.imagePaths.mapNotNull { rel ->
                        runCatching { java.io.File(root, rel).canonicalFile }.getOrNull()
                    }.filter { it.path.startsWith(root.path + java.io.File.separator) && it.isFile }
                }
                if (files.isNotEmpty()) {
                    Row(
                        Modifier.widthIn(max = 340.dp).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        files.forEach { f ->
                            coil.compose.AsyncImage(
                                model = f,
                                contentDescription = f.name,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.size(120.dp).clip(RoundedCornerShape(12.dp)),
                            )
                        }
                    }
                }
            }
            ai.devcodex.agent.ui.components.DynamicBubble(
                text = msg.content,
                backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 2000,
                modifier = Modifier.widthIn(max = 340.dp),
            )
        }
    }
}

// ============ AI 消息：全宽 + 头像 + 流式光标（rikkahub 布局） ============
@Composable
fun AssistantMessage(msg: Message, showAvatar: Boolean = true) {
    Row(Modifier.fillMaxWidth()) {
        if (showAvatar) {
            // AI 头像：M3E medium 圆角方块（12dp，与形状刻度一致）
            val avatarShape = RoundedCornerShape(12.dp)
            Box(
                Modifier
                    .padding(end = 10.dp, top = 2.dp)
                    .size(30.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, avatarShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.AutoAwesome, null,
                    Modifier.size(17.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Column(Modifier.weight(1f)) {
            if (!msg.thinking.isNullOrBlank()) ThinkingBlock(msg.thinking!!)
            if (msg.content.isBlank() && msg.toolCalls.isEmpty() && msg.thinking.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClaudeSpark(sparkSize = 18.dp, animate = true)
                    Text("思考中…", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else if (msg.content.isNotBlank()) {
                Text(
                    msg.content + if (msg.toolStatus == ToolStatus.RUNNING) " ▍" else "",
                    Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

// ============ 思考块（rikkahub 式细边框折叠） ============
/** Claude 风格星芒：12 根陶土橙放射线逐根伸缩（思考中动画 / 静态星标两用，自绘无外部素材） */
@Composable
fun ClaudeSpark(modifier: Modifier = Modifier, sparkSize: androidx.compose.ui.unit.Dp = 20.dp, animate: Boolean = true) {
    val progress = if (animate) {
        androidx.compose.animation.core.rememberInfiniteTransition(label = "spark")
            .animateFloat(
                initialValue = 0f, targetValue = 1f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(2400, easing = androidx.compose.animation.core.LinearEasing),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Restart,
                ),
                label = "sparkPhase",
            ).value
    } else 0f
    androidx.compose.foundation.Canvas(modifier.size(sparkSize)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rOuter = size.minDimension / 2f
        val rInner = rOuter * 0.22f
        val twoPi = (2.0 * Math.PI).toFloat()
        val stroke = 1.6.dp.toPx()  // 修复：像素单位在高密度屏上细成一点（装机实测主界面只剩橙色一撇）
        for (i in 0 until 12) {
            val phase = (progress + i / 12f) % 1f
            val pulse = 0.5f + 0.5f * kotlin.math.sin(phase * twoPi)
            val r = rInner + (rOuter - rInner) * (0.55f + 0.45f * pulse)
            val a = i * (twoPi / 12f)
            drawLine(
                color = androidx.compose.ui.graphics.Color(0xFFD97757).copy(alpha = 0.35f + 0.65f * pulse),
                start = androidx.compose.ui.geometry.Offset(cx + kotlin.math.cos(a) * rInner, cy + kotlin.math.sin(a) * rInner),
                end = androidx.compose.ui.geometry.Offset(cx + kotlin.math.cos(a) * r, cy + kotlin.math.sin(a) * r),
                strokeWidth = stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
        }
    }
}

@Composable
fun ThinkingBlock(text: String) {
    var expanded by remember { mutableStateOf(false) }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().animateContentSize().padding(bottom = 6.dp),
    ) {
        Column(Modifier.clickable { expanded = !expanded }.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    Icons.Filled.Psychology, null,
                    Modifier.size(14.dp), tint = MaterialTheme.colorScheme.tertiary,
                )
                Text(
                    if (expanded) "思考过程" else "已深度思考",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null,
                    Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (expanded) {
                Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ============ 工具卡片（Operit 式：专属图标 + 名称 + 参数摘要 + 状态） ============
/** Operit 式工具专属图标映射：一眼识别工具类型 */
private fun toolIconOf(name: String): androidx.compose.ui.graphics.vector.ImageVector = when {
    name.startsWith("fs_") -> Icons.Filled.Description
    name == "python_run" || name == "node_run" -> Icons.Filled.Code
    name == "http_request" -> Icons.Filled.Public
    name == "web_search" -> Icons.Filled.Search
    name.contains("image_generate") -> Icons.Filled.Image
    name.contains("video") -> Icons.Filled.PlayArrow
    name.startsWith("clipboard") -> Icons.Filled.ContentCopy
    name.startsWith("app_") -> Icons.Filled.Apps
    name == "screenshot_take" -> Icons.Filled.CameraAlt
    name.startsWith("calendar") -> Icons.Filled.DateRange
    name == "notify_post" || name == "alarm_set" -> Icons.Filled.Notifications
    name == "wifi_state" -> Icons.Filled.Wifi
    else -> Icons.Filled.Terminal
}

@Composable
fun ToolCard(msg: Message, argsJson: String = "", live: Boolean = true) {
    var expanded by remember { mutableStateOf(false) }
    val status = msg.toolStatus
    val result = msg.toolResult
    // 流光边框与转圈只在会话仍在运行且工具确实处于执行中时出现
    val running = live && status == ToolStatus.RUNNING
    val tc1 = MaterialTheme.colorScheme.primary
    val tc2 = MaterialTheme.colorScheme.tertiary
    val breath = rememberInfiniteTransition(label = "tool")
    val toff by breath.animateFloat(
        initialValue = 0f, targetValue = 400f,
        animationSpec = infiniteRepeatable(tween(1800, easing = androidx.compose.animation.core.LinearEasing)),
        label = "toff",
    )
    val tAlpha by breath.animateFloat(
        initialValue = 0.6f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200), androidx.compose.animation.core.RepeatMode.Reverse),
        label = "talpha",
    )
    val toolBrush = androidx.compose.ui.graphics.Brush.linearGradient(
        colors = listOf(tc1, tc2, tc1),
        start = androidx.compose.ui.geometry.Offset(toff - 400f, 0f),
        end = androidx.compose.ui.geometry.Offset(toff, 0f),
    )
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = if (running) androidx.compose.foundation.BorderStroke(1.dp, toolBrush)
                 else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().animateContentSize().padding(vertical = 2.dp),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
            ) {
                Icon(
                    toolIconOf(msg.toolName ?: ""), null,
                    Modifier.size(16.dp),
                    tint = when (status) {
                        ToolStatus.ERROR -> MaterialTheme.colorScheme.error
                        ToolStatus.DENIED -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> MaterialTheme.colorScheme.primary
                    },
                )
                Spacer(Modifier.width(8.dp))
                // Operit 式：工具名 + 参数摘要同行（未展开时一眼看清在干什么）
                Column(Modifier.weight(1f)) {
                    Text(
                        msg.toolName ?: "tool",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = Mono,
                    )
                    if (!expanded && argsJson.isNotBlank() && argsJson != "{}") {
                        Text(
                            argsJson.replace(Regex("\\s+"), " ").let { if (it.length > 48) it.take(48) + "…" else it },
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = Mono,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            maxLines = 1,
                        )
                    }
                }
                when (status) {
                    ToolStatus.RUNNING ->
                        if (live) ClaudeSpark(Modifier.size(14.dp), sparkSize = 14.dp, animate = true)
                        else Icon(Icons.Filled.Close, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    else -> {
                        // OpenMinis 式：完成后右侧灰字耗时（0.5s / 5s / 1.2m）
                        if (msg.toolMs > 0) {
                            val sec = msg.toolMs / 1000.0
                            Text(
                                if (sec >= 60) String.format("%.1fm", sec / 60) else String.format("%.1fs", sec),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = Mono,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            )
                        }
                        when (status) {
                            ToolStatus.PENDING ->
                                Icon(Icons.Filled.Schedule, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            ToolStatus.AWAITING_APPROVAL ->
                                Icon(Icons.Filled.Warning, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.tertiary)
                            ToolStatus.DONE -> Icon(Icons.Filled.CheckCircle, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                            ToolStatus.ERROR -> Icon(Icons.Filled.ErrorOutline, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.error)
                            ToolStatus.DENIED -> Icon(Icons.Filled.Block, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            else -> {}
                        }
                    }
                }
                if (expanded) Icon(Icons.Filled.ExpandLess, null, Modifier.size(14.dp))
                else Icon(Icons.Filled.ExpandMore, null, Modifier.size(14.dp))
            }
            // 未展开时结果首行摘要
            if (!expanded && !result.isNullOrBlank()) {
                Text(
                    run {
                        val lines = result.lineSequence().filter { it.isNotBlank() }.toList()
                        val first = lines.firstOrNull() ?: ""
                        if (first.length > 56 || lines.size > 1) first.take(56) + "…" else first
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = Mono,
                    color = if (status == ToolStatus.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            // 生图/视频工具结果中的 FILE: 行：在卡片内直接预览生成的媒体
            if (status == ToolStatus.DONE) MediaPreview(result)
            if (expanded) {
                if (argsJson.isNotBlank() && argsJson != "{}") {
                    Text(
                        "参数",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Text(
                        argsJson.take(1200),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = Mono,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                result?.let {
                    Text(
                        it.take(3000),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = Mono,
                        fontSize = 11.sp,
                        color = if (status == ToolStatus.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

// ============ 审批卡片 ============
@Composable
fun ApprovalCard(
    reason: String,
    toolName: String,
    argsJson: String = "",
    onAllow: () -> Unit,
    onAlwaysAllow: () -> Unit,
    onDeny: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Warning, null, Modifier.size(16.dp))
                Text("权限确认 · $toolName", style = MaterialTheme.typography.titleSmall)
            }
            Spacer(Modifier.padding(3.dp))
            Text(reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
            // P0 审计修复：显示工具实际参数（不再盲批）
            if (argsJson.isNotBlank()) {
                Spacer(Modifier.padding(2.dp))
                var showArgs by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(
                        if (showArgs) "▾ 参数" else "▸ 参数",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.clickable { showArgs = !showArgs },
                    )
                }
                if (showArgs) {
                    Text(
                        argsJson.take(400),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        maxLines = 6,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().background(
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                            androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                        ).padding(6.dp),
                    )
                }
            }
            Spacer(Modifier.padding(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.align(Alignment.End)) {
                TextButton(onClick = onDeny) { Text("拒绝") }
                TextButton(onClick = onAlwaysAllow) { Text("总是允许") }
                FilledIconButton(onClick = onAllow, modifier = Modifier.heightIn(min = 36.dp)) {
                    Icon(Icons.Filled.PlayArrow, "允许一次")
                }
            }
        }
    }
}

// ============ 输入栏（rikkahub 式：大圆角顶部容器 + 模型 chip + 圆形发送） ============
@Composable
fun InputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    running: Boolean,
    modelId: String,
    modelLabel: String?,
    curCtx: Int,
    effort: String,
    modelMaxCtx: Int,
    onCtx: (Int) -> Unit,
    onEffort: (String) -> Unit,
    onCompact: () -> Unit = {},
    ctxUsedPct: Int = 0,
    usageOutTokens: Int = 0,
    onPickModel: () -> Unit,
    onAttach: () -> Unit = {},
) {
    val effortLevels = listOf("", "low", "medium", "high", "xhigh", "max", "ultra")
    val effortLabels = mapOf("" to "Faster: Off", "low" to "Low", "medium" to "Medium", "high" to "High", "xhigh" to "xHigh", "max" to "Max", "ultra" to "Smarter: Ultra")
    val optionsExpanded = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    // Operit 视觉：通栏白底输入区（顶部分割线，不再悬浮圆角卡片）
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().imePadding(),
    ) {
        Column(Modifier.fillMaxWidth().animateContentSize()) {
            androidx.compose.material3.HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            )
            // v0.4.17 Operit 式输入区顶行：胶囊模型选择器（浅底大圆角+logo+名+chevron）
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable { onPickModel() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    ai.devcodex.agent.ui.components.ModelLogo(modelId.ifBlank { "?" }, 18.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        modelLabel ?: "＋ 选择模型",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 150.dp),
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(Icons.Filled.ArrowDropDown, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(10.dp))
                if (running) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(androidx.compose.foundation.shape.CircleShape).background(MaterialTheme.colorScheme.primary))
                        Spacer(Modifier.width(4.dp))
                        Text("运行中", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.weight(1f))
                // v0.4.17 Operit settingsBar 同款：思考项（点开下拉菜单选档，右侧统一入口）
                var thinkingMenu by remember { mutableStateOf(false) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                        .background(if (effort.isNotBlank()) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable { thinkingMenu = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(14.dp), tint = if (effort.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "思考：" + (effortLabels[effort] ?: effort.ifBlank { "关闭" }),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (effort.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (thinkingMenu) {
                    // M3E 滑块选择器（ChatGPT 式）：弹出卡片 + 7 档吸附滑轨
                    val effortOrder = listOf("", "low", "medium", "high", "xhigh", "max", "ultra")
                    val selIdx = effortOrder.indexOfFirst { it == effort }.coerceAtLeast(0)
                    androidx.compose.ui.window.Popup(
                        alignment = androidx.compose.ui.Alignment.BottomEnd,
                        offset = androidx.compose.ui.unit.IntOffset(0, -8),
                        onDismissRequest = { thinkingMenu = false },
                        properties = androidx.compose.ui.window.PopupProperties(focusable = true),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tonalElevation = 3.dp,
                            shadowElevation = 6.dp,
                        ) {
                            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Text(
                                    effortLabels[effort] ?: "关闭",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.height(8.dp))
                                EffortSlider(
                                    count = effortOrder.size,
                                    selectedIndex = selIdx,
                                    onSelect = { idx -> onEffort(effortOrder[idx]) },
                                )
                            }
                        }
                    }
                }
            }
            // M3E 输入区：full 胶囊容器 + surfaceContainerHigh 表面色分层（替代描边）+ 圆钮组
            val operitInputShape = androidx.compose.foundation.shape.CircleShape
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.foundation.text.BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.weight(1f).heightIn(min = 42.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                    maxLines = 5,
                    minLines = 1,
                    decorationBox = { innerTextField ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(operitInputShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (value.isEmpty()) {
                                    Text(
                                        text = "有什么能帮你的？",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                innerTextField()
                            }
                        }
                    },
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .clickable { onAttach() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "+",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(Modifier.width(8.dp))
                // M3E：发送钮按压时用 fastSpatial 弹簧缩放（形状反馈）
                val sendInteractionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                val sendPressed by sendInteractionSource.collectIsPressedAsState()
                val sendScale by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (sendPressed) 0.88f else 1f,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                    label = "sendScale",
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer {
                            scaleX = sendScale
                            scaleY = sendScale
                        }
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(if (running) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                        .clickable(
                            interactionSource = sendInteractionSource,
                            indication = androidx.compose.material3.ripple(),
                        ) { if (running) onStop() else onSend() },
                    contentAlignment = Alignment.Center,
                ) {
                    if (running) Icon(Icons.Filled.Stop, "停止", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onError)
                    else Icon(Icons.AutoMirrored.Filled.Send, "发送", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}



/**
 * M3E 档位滑块（ChatGPT thinking effort 式）：
 * 7 档吸附滑轨 + 刻度点 + 弹簧拇指（fastSpatial），拖动实时吸附最近档。
 */
@Composable
private fun EffortSlider(count: Int, selectedIndex: Int, onSelect: (Int) -> Unit) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val activeColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.outlineVariant
    val density = androidx.compose.ui.platform.LocalDensity.current
    val trackHeight = 44.dp
    val thumbSize = 22.dp
    var trackWidthPx by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    val progress = androidx.compose.animation.core.remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(selectedIndex, count) {
        progress.animateTo(
            targetValue = if (count <= 1) 0f else selectedIndex / (count - 1f),
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        )
    }
    val stepWidth = if (count <= 1) 0f else 1f / (count - 1)

    fun selectAt(xPx: Float) {
        if (trackWidthPx <= 0f) return
        val ratio = (xPx / trackWidthPx).coerceIn(0f, 1f)
        val idx = Math.round(ratio / stepWidth).toInt().coerceIn(0, count - 1)
        if (idx != selectedIndex) onSelect(idx)
    }

    Box(
        Modifier
            .width(220.dp)
            .height(trackHeight)
            .onSizeChanged { trackWidthPx = it.width.toFloat() - with(density) { thumbSize.toPx() } }
            .pointerInput(count) {
                androidx.compose.foundation.gestures.detectDragGestures(
                    onDragStart = { off -> selectAt(off.x - with(density) { thumbSize.toPx() } / 2f) },
                ) { change, _ ->
                    change.consume()
                    val thumbCenter = change.position.x - with(density) { thumbSize.toPx() } / 2f
                    selectAt(thumbCenter)
                }
            }
            .pointerInput(count) {
                androidx.compose.foundation.gestures.detectTapGestures { off ->
                    selectAt(off.x - with(density) { thumbSize.toPx() } / 2f)
                }
            },
    ) {
        // 轨道 + 刻度点（Canvas 自绘）
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val y = size.height / 2f
            val inset = thumbSize.toPx() / 2f
            val left = inset
            val right = size.width - inset
            val stroke = 4.dp.toPx()
            drawLine(trackColor, androidx.compose.ui.geometry.Offset(left, y), androidx.compose.ui.geometry.Offset(right, y), stroke, androidx.compose.ui.graphics.StrokeCap.Round)
            // 已选段高亮
            val activeEnd = left + (right - left) * progress.value
            drawLine(activeColor, androidx.compose.ui.geometry.Offset(left, y), androidx.compose.ui.geometry.Offset(activeEnd, y), stroke, androidx.compose.ui.graphics.StrokeCap.Round)
            // 刻度点
            for (i in 0 until count) {
                val cx = left + (right - left) * (if (count <= 1) 0f else i / (count - 1f))
                drawCircle(dotColor, radius = 2.5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(cx, y))
            }
        }
        // 拇指（弹簧动画）
        Box(
            Modifier
                .offset { androidx.compose.ui.unit.IntOffset(x = (progress.value * trackWidthPx).toInt(), y = 0) }
                .size(thumbSize)
                .background(MaterialTheme.colorScheme.surface, CircleShape)
                .border(2.dp, activeColor, CircleShape),
        )
    }
}
