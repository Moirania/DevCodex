package ai.devcodex.agent.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ai.devcodex.agent.R

/** Google Sans Flex 变量字体（移植自 rikkahub 方案）：weight/grade/ROND/opsz 四轴 */
object FlexFonts {
    val GoogleSansFlex = FontFamily(
        Font(R.font.google_sans_flex, weight = FontWeight.Normal),
        Font(R.font.google_sans_flex, weight = FontWeight.Medium),
        Font(R.font.google_sans_flex, weight = FontWeight.SemiBold),
        Font(R.font.google_sans_flex, weight = FontWeight.Bold),
    )
    val JetBrainsMono = FontFamily(
        Font(R.font.jetbrains_mono, weight = FontWeight.Normal),
        Font(R.font.jetbrains_mono, weight = FontWeight.Medium),
        Font(R.font.jetbrains_mono, weight = FontWeight.SemiBold),
    )
    val System = FontFamily.Default

    val AnthropicSerif by lazy { FontFamily(androidx.compose.ui.text.font.Font(R.font.anthropic_serif)) }
    val OplusSerif by lazy { FontFamily(androidx.compose.ui.text.font.Font(R.font.oplus_serif)) }

    /** v0.4.18：FontFamily 实例→名字（m3l 正文渲染取 R.font 用） */
    fun nameOf(fam: FontFamily?): String = when (fam) {
        GoogleSansFlex -> "gsf"
        JetBrainsMono -> "mono"
        AnthropicSerif -> "anthropic"
        OplusSerif -> "oplus"
        else -> ""
    }

    fun byId(id: String): FontFamily = when {
        id.startsWith("custom:") -> ai.devcodex.agent.tools.BuiltinTools.appContext()
            ?.let { CustomFonts.family(it, id.removePrefix("custom:")) } ?: System
        id == "gsf" -> GoogleSansFlex
        id == "mono" -> JetBrainsMono
        id == "serif" -> FontFamily.Serif
        id == "anthropic" -> AnthropicSerif
        id == "oplus" -> OplusSerif
        else -> System
    }
}

private fun flexStyle(size: Int, weight: FontWeight, mono: Boolean = false): TextStyle {
    val family = if (mono) FlexFonts.JetBrainsMono else FlexFonts.GoogleSansFlex
    return TextStyle(
        fontFamily = family,
        fontSize = size.sp,
        fontWeight = weight,
    )
}

/** M3 排版：应用字体(appFont) + 对话字体(chatFont) 双轨 */
fun dcTypography(appFont: String = "gsf", chatFont: String = "gsf"): Typography {
    val chatMono = chatFont == "mono"
    val chatFamily = FlexFonts.byId(chatFont)   // 对话字体全量支持（anthropic/oplus/serif/mono/gsf）
    val base = Typography(
        displaySmall = flexStyle(36, FontWeight.Normal),
        headlineLarge = flexStyle(32, FontWeight.Normal),
        headlineMedium = flexStyle(28, FontWeight.Normal),
        headlineSmall = flexStyle(24, FontWeight.Normal),
        titleLarge = flexStyle(22, FontWeight.Normal),
        titleMedium = flexStyle(16, FontWeight.Medium),
        titleSmall = flexStyle(14, FontWeight.Medium),
        bodyLarge = flexStyle(16, FontWeight.Normal, chatMono),
        bodyMedium = flexStyle(14, FontWeight.Normal, chatMono),
        bodySmall = flexStyle(12, FontWeight.Normal, chatMono),
        labelLarge = flexStyle(14, FontWeight.Medium),
        labelMedium = flexStyle(12, FontWeight.Medium),
        labelSmall = flexStyle(11, FontWeight.Medium),
    )
    val appFamily = FlexFonts.byId(appFont)
    // 对话字体（body 三级）应用 chatFont 家族（anthropic/oplus/serif 实时生效）
    val withChat = if (chatFamily == FlexFonts.GoogleSansFlex) base else base.copy(
        bodyLarge = base.bodyLarge.copy(fontFamily = chatFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = chatFamily),
        bodySmall = base.bodySmall.copy(fontFamily = chatFamily),
    )
    if (appFamily == FlexFonts.GoogleSansFlex) return withChat
    return withChat.copy(
        displaySmall = withChat.displaySmall.copy(fontFamily = appFamily),
        headlineLarge = withChat.headlineLarge.copy(fontFamily = appFamily),
        headlineMedium = withChat.headlineMedium.copy(fontFamily = appFamily),
        headlineSmall = withChat.headlineSmall.copy(fontFamily = appFamily),
        titleLarge = withChat.titleLarge.copy(fontFamily = appFamily),
        titleMedium = withChat.titleMedium.copy(fontFamily = appFamily),
        titleSmall = withChat.titleSmall.copy(fontFamily = appFamily),
        labelLarge = withChat.labelLarge.copy(fontFamily = appFamily),
        labelMedium = withChat.labelMedium.copy(fontFamily = appFamily),
        labelSmall = withChat.labelSmall.copy(fontFamily = appFamily),
    )
}

/**
 * M3E Emphasized 强调字阶：字号/行高/字距与常规一致，只提字重。
 * 用于：选中项、未读、主操作、英雄标题。同一屏控制在 1~2 处。
 */
object DcEmphasized {
    /** 英雄数字、空状态大标题（display-medium 45sp → Medium 500） */
    val displayMedium = flexStyleEmphasized(45, FontWeight.Medium)

    /** 页面主标题（headline-medium 28sp → Medium 500） */
    val headlineMedium = flexStyleEmphasized(28, FontWeight.Medium)

    /** 区块大标题（headline-small 24sp → Medium 500） */
    val headlineSmall = flexStyleEmphasized(24, FontWeight.Medium)

    /** 卡片/列表主行（title-large 22sp → Medium 500） */
    val titleLarge = flexStyleEmphasized(22, FontWeight.Medium)

    /** 强调行标题（title-medium 16sp → Bold 700） */
    val titleMedium = flexStyleEmphasized(16, FontWeight.Bold)

    /** 小型强调标签（title-small 14sp → Bold 700） */
    val titleSmall = flexStyleEmphasized(14, FontWeight.Bold)

    /** 正文强调（body-large 16sp → Medium 500） */
    val bodyLarge = flexStyleEmphasized(16, FontWeight.Medium)

    /** 正文强调（body-medium 14sp → Medium 500） */
    val bodyMedium = flexStyleEmphasized(14, FontWeight.Medium)

    /** 按钮标签强调（label-large 14sp → Bold 700） */
    val labelLarge = flexStyleEmphasized(14, FontWeight.Bold)
}

private fun flexStyleEmphasized(size: Int, weight: FontWeight): TextStyle {
    return TextStyle(
        fontFamily = FlexFonts.GoogleSansFlex,
        fontSize = size.sp,
        fontWeight = weight,
    )
}
