package net.h00nghaii.h2calendar.ui.theme

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Quy chuẩn kích thước khoảng cách (Spacing), bo góc (Corner Radii),
 * kích thước nút (Button Sizes) và cỡ chữ (Font Sizes) đồng bộ cho toàn bộ ứng dụng H2Calendar.
 */
object AppDimensions {
    // Spacing standards
    val spaceXs: Dp = 4.dp
    val spaceSm: Dp = 8.dp
    val spaceMd: Dp = 12.dp
    val spaceLg: Dp = 16.dp
    val spaceXl: Dp = 24.dp

    // Corner radius standards
    val radiusSmall: Dp = 8.dp
    val radiusMedium: Dp = 10.dp
    val radiusLarge: Dp = 14.dp
    val radiusXLarge: Dp = 18.dp

    val shapeSmall = RoundedCornerShape(radiusSmall)
    val shapeMedium = RoundedCornerShape(radiusMedium)
    val shapeLarge = RoundedCornerShape(radiusLarge)
    val shapeXLarge = RoundedCornerShape(radiusXLarge)

    // Button Height standards
    val buttonHeightSmall: Dp = 34.dp
    val buttonHeightMedium: Dp = 40.dp
    val buttonHeightLarge: Dp = 46.dp

    // Button Padding standards
    val buttonPaddingSmall = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
    val buttonPaddingMedium = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
    val buttonPaddingLarge = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

    // Icon Button Size standards
    val iconButtonSizeSmall: Dp = 32.dp
    val iconButtonSizeMedium: Dp = 38.dp
    val iconButtonSizeLarge: Dp = 44.dp

    // Icon Inner Vector Size standards
    val iconSizeMicro: Dp = 14.dp
    val iconSizeSmall: Dp = 16.dp
    val iconSizeMedium: Dp = 18.dp
    val iconSizeLarge: Dp = 20.dp
    val iconSizeXLarge: Dp = 24.dp

    // Chip Standards
    val chipHeight: Dp = 34.dp
    val chipShape = RoundedCornerShape(9.dp)
    val chipPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)

    // Font Size standards (sp)
    val fontDisplayLarge: TextUnit = 26.sp
    val fontTitleLarge: TextUnit = 20.sp
    val fontTitleMedium: TextUnit = 16.sp
    val fontTitleSmall: TextUnit = 14.sp
    val fontBodyLarge: TextUnit = 15.sp
    val fontBodyMedium: TextUnit = 13.5.sp
    val fontBodySmall: TextUnit = 12.sp
    val fontLabelLarge: TextUnit = 13.5.sp
    val fontLabelMedium: TextUnit = 12.sp
    val fontLabelSmall: TextUnit = 10.5.sp

    // Grid specific micro font sizes
    val fontFocusDayNumber: TextUnit = 30.sp
    val fontGridSolarDay: TextUnit = 15.sp
    val fontGridLunarDay: TextUnit = 10.sp
    val fontYearGridSolarDay: TextUnit = 9.5.sp
    val fontYearGridLunarDay: TextUnit = 7.5.sp
}
