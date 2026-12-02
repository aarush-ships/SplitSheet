package com.splitsheet.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.SplitType

@Immutable
data class PillColors(val bg: Color, val fg: Color)

@Immutable
data class AvatarColors(val bg: Color, val fg: Color, val ring: Color)

@Immutable
data class SplitSheetColors(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val header: Color,
    val ink: Color,
    val secondary: Color,
    val muted: Color,
    val accent: Color,
    val accentText: Color,
    val hairline: Color,
    val selectedRow: Color,
    val positive: Color,
    val negative: Color,
    val warning: Color,
    private val statusPills: Map<ExpenseStatus, PillColors>,
    private val splitTypePills: Map<SplitType, PillColors>,
    private val categoryPills: Map<ExpenseCategory, PillColors>,
    private val avatarPalette: List<AvatarColors>
) {
    fun statusPill(status: ExpenseStatus): PillColors = statusPills.getValue(status)
    fun splitTypePill(splitType: SplitType): PillColors = splitTypePills.getValue(splitType)
    fun categoryPill(category: ExpenseCategory): PillColors = categoryPills.getValue(category)
    fun avatarColors(index: Int): AvatarColors = avatarPalette[Math.floorMod(index, avatarPalette.size)]
}

val LightSplitSheetColors = SplitSheetColors(
    isDark = false,
    canvas = Color(0xFFFFFFFF),
    surface = Color(0xFFF7F7F8),
    header = Color(0xFFFAFAFB),
    ink = Color(0xFF1D1D1F),
    secondary = Color(0xFF6E6E73),
    muted = Color(0xFF8E8E93),
    accent = Color(0xFF007AFF),
    accentText = Color(0xFF0062CC),
    hairline = Color(0x14000000),
    selectedRow = Color(0x14007AFF),
    positive = Color(0xFF137333),
    negative = Color(0xFFC62828),
    warning = Color(0xFFB25E09),
    statusPills = mapOf(
        ExpenseStatus.SETTLED to PillColors(Color(0xFFE8F8EE), Color(0xFF137333)),
        ExpenseStatus.PENDING to PillColors(Color(0xFFFEF3E2), Color(0xFFB25E09)),
        ExpenseStatus.PARTIAL to PillColors(Color(0xFFE6F2FF), Color(0xFF0055B3)),
        ExpenseStatus.FLAGGED to PillColors(Color(0xFFFDECEB), Color(0xFFC62828)),
        ExpenseStatus.REIMBURSABLE to PillColors(Color(0xFFE6F7F7), Color(0xFF006B6B)),
        ExpenseStatus.WAIVED to PillColors(Color(0xFFF2F2F7), Color(0xFF48484A))
    ),
    splitTypePills = mapOf(
        SplitType.EQUAL to PillColors(Color(0xFFEEF0FF), Color(0xFF3B44B8)),
        SplitType.EXACT to PillColors(Color(0xFFE8F7F4), Color(0xFF0E6B5E)),
        SplitType.PERCENT to PillColors(Color(0xFFF5ECFF), Color(0xFF6E2EB8)),
        SplitType.SHARES to PillColors(Color(0xFFFFF4E5), Color(0xFF9A4A00)),
        SplitType.IOU to PillColors(Color(0xFFFFF0F5), Color(0xFFAD1457))
    ),
    categoryPills = mapOf(
        ExpenseCategory.GROCERIES to PillColors(Color(0xFFE7F6EC), Color(0xFF166534)),
        ExpenseCategory.DINING to PillColors(Color(0xFFFFF2E6), Color(0xFF9A3E00)),
        ExpenseCategory.RENT to PillColors(Color(0xFFEBF3FF), Color(0xFF0055B3)),
        ExpenseCategory.TRAVEL to PillColors(Color(0xFFEDF1FF), Color(0xFF2D47A8)),
        ExpenseCategory.UTILITIES to PillColors(Color(0xFFFDF6E3), Color(0xFF855800)),
        ExpenseCategory.SUBSCRIPTIONS to PillColors(Color(0xFFF4EDFF), Color(0xFF6B21A8)),
        ExpenseCategory.HOME to PillColors(Color(0xFFE8F6FA), Color(0xFF0C6478)),
        ExpenseCategory.FUN to PillColors(Color(0xFFFCECF3), Color(0xFF9D174D))
    ),
    avatarPalette = listOf(
        AvatarColors(Color(0xFFEBF3FF), Color(0xFF0055B3), Color(0xFF0062CC)),
        AvatarColors(Color(0xFFE7F6EC), Color(0xFF166534), Color(0xFF1D7A40)),
        AvatarColors(Color(0xFFFFF2E6), Color(0xFF9A3E00), Color(0xFFB54A00)),
        AvatarColors(Color(0xFFF4EDFF), Color(0xFF6B21A8), Color(0xFF7E2BC2)),
        AvatarColors(Color(0xFFFCECF3), Color(0xFF9D174D), Color(0xFFB81D5B)),
        AvatarColors(Color(0xFFE8F6FA), Color(0xFF0C6478), Color(0xFF0E748C)),
        AvatarColors(Color(0xFFFDF6E3), Color(0xFF855800), Color(0xFF996600)),
        AvatarColors(Color(0xFFEDF1FF), Color(0xFF2D47A8), Color(0xFF3B59C7))
    )
)

val DarkSplitSheetColors = SplitSheetColors(
    isDark = true,
    canvas = Color(0xFF141416),
    surface = Color(0xFF1C1C1F),
    header = Color(0xFF1A1A1D),
    ink = Color(0xFFF5F5F7),
    secondary = Color(0xFF98989D),
    muted = Color(0xFF7C7C82),
    accent = Color(0xFF0A84FF),
    accentText = Color(0xFF409CFF),
    hairline = Color(0x16FFFFFF),
    selectedRow = Color(0x220A84FF),
    positive = Color(0xFF5CE08B),
    negative = Color(0xFFFF6961),
    warning = Color(0xFFFFB340),
    statusPills = mapOf(
        ExpenseStatus.SETTLED to PillColors(Color(0xFF163322), Color(0xFF5CE08B)),
        ExpenseStatus.PENDING to PillColors(Color(0xFF362611), Color(0xFFFFB340)),
        ExpenseStatus.PARTIAL to PillColors(Color(0xFF122742), Color(0xFF5AC8FA)),
        ExpenseStatus.FLAGGED to PillColors(Color(0xFF3B1818), Color(0xFFFF6961)),
        ExpenseStatus.REIMBURSABLE to PillColors(Color(0xFF112F30), Color(0xFF5AC8C8)),
        ExpenseStatus.WAIVED to PillColors(Color(0xFF2C2C2E), Color(0xFFAEAEB2))
    ),
    splitTypePills = mapOf(
        SplitType.EQUAL to PillColors(Color(0xFF1E2140), Color(0xFF8E97FF)),
        SplitType.EXACT to PillColors(Color(0xFF132E2B), Color(0xFF6EE7D8)),
        SplitType.PERCENT to PillColors(Color(0xFF2B1B3D), Color(0xFFC78BFF)),
        SplitType.SHARES to PillColors(Color(0xFF332414), Color(0xFFFFB866)),
        SplitType.IOU to PillColors(Color(0xFF3A1727), Color(0xFFFF7AA8))
    ),
    categoryPills = mapOf(
        ExpenseCategory.GROCERIES to PillColors(Color(0xFF142E1E), Color(0xFF6EE79E)),
        ExpenseCategory.DINING to PillColors(Color(0xFF332114), Color(0xFFFFA966)),
        ExpenseCategory.RENT to PillColors(Color(0xFF16283D), Color(0xFF78B8FF)),
        ExpenseCategory.TRAVEL to PillColors(Color(0xFF1B233D), Color(0xFF94B2FF)),
        ExpenseCategory.UTILITIES to PillColors(Color(0xFF302812), Color(0xFFF5CA5C)),
        ExpenseCategory.SUBSCRIPTIONS to PillColors(Color(0xFF2A1B38), Color(0xFFD2A8FF)),
        ExpenseCategory.HOME to PillColors(Color(0xFF132C33), Color(0xFF6CD6ED)),
        ExpenseCategory.FUN to PillColors(Color(0xFF361828), Color(0xFFFF8FC0))
    ),
    avatarPalette = listOf(
        AvatarColors(Color(0xFF16283D), Color(0xFF78B8FF), Color(0xFF54A3FF)),
        AvatarColors(Color(0xFF142E1E), Color(0xFF6EE79E), Color(0xFF4ADE80)),
        AvatarColors(Color(0xFF332114), Color(0xFFFFA966), Color(0xFFFF9240)),
        AvatarColors(Color(0xFF2A1B38), Color(0xFFD2A8FF), Color(0xFFC084FC)),
        AvatarColors(Color(0xFF361828), Color(0xFFFF8FC0), Color(0xFFF472B6)),
        AvatarColors(Color(0xFF132C33), Color(0xFF6CD6ED), Color(0xFF38BDF8)),
        AvatarColors(Color(0xFF302812), Color(0xFFF5CA5C), Color(0xFFFACC15)),
        AvatarColors(Color(0xFF1B233D), Color(0xFF94B2FF), Color(0xFF818CF8))
    )
)
