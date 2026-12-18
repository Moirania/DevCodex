package ai.devcodex.agent.m3l

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Unified Diff 渲染器（GitHub 式）：
 * - 行背景色带：ADD 绿 / REMOVE 红 / HUNK 蓝 / 文件头灰
 * - 双列行号（old/new），从 @@ -a,b +c,d @@ 头解析递增
 * - 行内 +/− 前缀符号独立着色，内容保持等宽字体
 * - 横向滚动与普通代码块一致
 */

internal enum class DiffLineKind { HEADER, HUNK, ADD, REMOVE, CONTEXT }

internal data class DiffLine(
    val kind: DiffLineKind,
    val oldNo: Int?,
    val newNo: Int?,
    val marker: Char,       // '+' '-' '@' ' ' 或 'd'(文件头)
    val content: AnnotatedString,
)

/** unified diff 行配色（light / dark 两套，GitHub 惯例语义色） */
internal data class DiffPalette(
    val addBg: Color,
    val addText: Color,
    val addMarker: Color,
    val removeBg: Color,
    val removeText: Color,
    val removeMarker: Color,
    val hunkBg: Color,
    val hunkText: Color,
    val headerText: Color,
    val numberText: Color,
)

internal fun diffPalette(dark: Boolean): DiffPalette = if (dark) DiffPalette(
    addBg = Color(0xFF12261E),
    addText = Color(0xFF7EE2B8),
    addMarker = Color(0xFF3FB950),
    removeBg = Color(0xFF2E1519),
    removeText = Color(0xFFFFB3B0),
    removeMarker = Color(0xFFF85149),
    hunkBg = Color(0xFF151E2E),
    hunkText = Color(0xFF79B8FF),
    headerText = Color(0xFF8B949E),
    numberText = Color(0xFF6E7681),
) else DiffPalette(
    addBg = Color(0xFFDAFBE1),
    addText = Color(0xFF116329),
    addMarker = Color(0xFF1A7F37),
    removeBg = Color(0xFFFFEBE9),
    removeText = Color(0xFF82071E),
    removeMarker = Color(0xFFCF222E),
    hunkBg = Color(0xFFDDF4FF),
    hunkText = Color(0xFF0550AE),
    headerText = Color(0xFF57606A),
    numberText = Color(0xFF8C959F),
)

private val HUNK_REGEX = Regex("""^@@\s*-(\d+)(?:,(\d+))?\s*\+(\d+)(?:,(\d+))?\s*@@""")

/** 解析 unified diff 文本为结构化行（行号随 hunk 头推进） */
internal fun parseUnifiedDiff(code: String, palette: DiffPalette): List<DiffLine> {
    val rawLines = code.replace("\r\n", "\n").replace('\r', '\n').split("\n")
    val result = ArrayList<DiffLine>(rawLines.size)
    var oldNo = 0
    var newNo = 0

    rawLines.forEach { raw ->
        when {
            raw.startsWith("diff --git") || raw.startsWith("index ") || raw.startsWith("similarity ") -> {
                result += DiffLine(DiffLineKind.HEADER, null, null, 'd', buildAnnotatedString {
                    withStyle(SpanStyle(color = palette.headerText, fontWeight = FontWeight.Bold)) { append(raw) }
                })
            }
            raw.startsWith("--- ") || raw.startsWith("+++ ") -> {
                val isNew = raw.startsWith("+++ ")
                result += DiffLine(DiffLineKind.HEADER, null, null, 'd', buildAnnotatedString {
                    withStyle(SpanStyle(color = palette.headerText)) {
                        append(if (isNew) "+++ " else "--- ")
                    }
                    withStyle(SpanStyle(color = if (isNew) palette.addText else palette.removeText, fontWeight = FontWeight.Bold)) {
                        append(raw.substring(4))
                    }
                })
            }
            raw.startsWith("@@") -> {
                val m = HUNK_REGEX.find(raw)
                if (m != null) {
                    oldNo = m.groupValues[1].toIntOrNull() ?: 0
                    newNo = m.groupValues[3].toIntOrNull() ?: 0
                }
                result += DiffLine(DiffLineKind.HUNK, null, null, '@', buildAnnotatedString {
                    withStyle(SpanStyle(color = palette.hunkText, fontWeight = FontWeight.Bold)) { append(raw) }
                })
            }
            raw.startsWith("+") -> {
                result += DiffLine(DiffLineKind.ADD, null, newNo, '+', buildAnnotatedString {
                    withStyle(SpanStyle(color = palette.addMarker, fontWeight = FontWeight.Bold)) { append("+") }
                    withStyle(SpanStyle(color = palette.addText)) { append(raw.substring(1)) }
                })
                newNo++
            }
            raw.startsWith("-") -> {
                result += DiffLine(DiffLineKind.REMOVE, oldNo, null, '-', buildAnnotatedString {
                    withStyle(SpanStyle(color = palette.removeMarker, fontWeight = FontWeight.Bold)) { append("-") }
                    withStyle(SpanStyle(color = palette.removeText)) { append(raw.substring(1)) }
                })
                oldNo++
            }
            else -> {
                // CONTEXT 行（可能以空格开头；\ No newline at end of file 等尾注也归此类）
                result += DiffLine(DiffLineKind.CONTEXT, oldNo, newNo, ' ', AnnotatedString(raw))
                oldNo++
                newNo++
            }
        }
    }
    return result
}

/** 渲染结构化 diff 行（在 CodeBlockView 的 diff 分支内调用） */
@Composable
internal fun UnifiedDiffBody(
    diffLines: List<DiffLine>,
    palette: DiffPalette,
    baseTextColor: Color,
    horizontalState: ScrollState,
    modifier: Modifier = Modifier,
) {
    val numberWidth = 30.dp
    val mono = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 18.sp)
    Column(
        modifier
            .fillMaxWidth()
            .horizontalScroll(horizontalState)
            .padding(bottom = 12.dp)
    ) {
        diffLines.forEach { line ->
            val (bg, contentColor) = when (line.kind) {
                DiffLineKind.ADD -> palette.addBg to palette.addText
                DiffLineKind.REMOVE -> palette.removeBg to palette.removeText
                DiffLineKind.HUNK -> palette.hunkBg to palette.hunkText
                else -> Color.Transparent to baseTextColor
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(bg)
                    .padding(vertical = 0.5.dp)
            ) {
                // 双列行号：old / new
                BasicText(
                    text = line.oldNo?.toString().orEmpty(),
                    modifier = Modifier.width(numberWidth).padding(start = 8.dp),
                    style = mono.copy(color = palette.numberText),
                )
                BasicText(
                    text = line.newNo?.toString().orEmpty(),
                    modifier = Modifier.width(numberWidth),
                    style = mono.copy(color = palette.numberText),
                )
                Box(Modifier.width(14.dp), contentAlignment = Alignment.Center) {
                    BasicText(
                        text = line.marker.toString(),
                        style = mono.copy(
                            color = when (line.kind) {
                                DiffLineKind.ADD -> palette.addMarker
                                DiffLineKind.REMOVE -> palette.removeMarker
                                DiffLineKind.HUNK -> palette.hunkText
                                else -> palette.numberText
                            },
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                BasicText(
                    text = line.content,
                    modifier = Modifier.padding(start = 4.dp, end = 12.dp),
                    style = mono.copy(color = contentColor),
                )
            }
        }
    }
}
