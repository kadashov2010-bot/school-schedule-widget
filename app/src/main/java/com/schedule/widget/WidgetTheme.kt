package com.schedule.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import androidx.core.content.ContextCompat

enum class WidgetTheme(val title: String) {
    SYSTEM("Система (может работать некорректно)"),
    STANDARD("Стандарт (тёмно-серый)"),
    ORANGE("Оранжевый"),
    STEEL_BLUE("Приглушённый синий"),
    PINE_GREEN("Хвойный зелёный"),
    OLIVE("Оливковый"),
    TEAL("Морской бирюзовый"),
    PLUM("Приглушённый фиолетовый"),
    BURGUNDY("Бордовый"),
    DUSTY_ROSE("Пыльно-розовый"),
    SAND("Песочный")
}

data class ThemePalette(
    val bgColor: Int,
    val leftCardColor: Int,
    val afterCardColor: Int,
    val borderColor: Int,
    val cardBorderColor: Int,
    val accentColor: Int,
    val textTitle: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val textMeta: Int
)

object WidgetThemes {

    fun resolve(context: Context, theme: WidgetTheme): ThemePalette {
        return when (theme) {
            WidgetTheme.SYSTEM -> resolveSystem(context)
            WidgetTheme.STANDARD -> ThemePalette(
                bgColor = Color.parseColor("#18181A"),
                leftCardColor = Color.parseColor("#2A2A2E"),
                afterCardColor = Color.parseColor("#252529"),
                borderColor = Color.parseColor("#B8BCC4"),
                cardBorderColor = Color.parseColor("#9DA2AC"),
                accentColor = Color.parseColor("#CFD3DB"),
                textTitle = Color.parseColor("#FFFFFF"),
                textPrimary = Color.parseColor("#F0F1F4"),
                textSecondary = Color.parseColor("#B2B6BE"),
                textMeta = Color.parseColor("#D4D7DE")
            )
            WidgetTheme.ORANGE -> ThemePalette(
                bgColor = Color.parseColor("#2C221A"),
                leftCardColor = Color.parseColor("#443529"),
                afterCardColor = Color.parseColor("#3E3126"),
                borderColor = Color.parseColor("#F09544"),
                cardBorderColor = Color.parseColor("#E6A05C"),
                accentColor = Color.parseColor("#F09544"),
                textTitle = Color.parseColor("#FFFFFF"),
                textPrimary = Color.parseColor("#F5EFE8"),
                textSecondary = Color.parseColor("#C9BCAE"),
                textMeta = Color.parseColor("#E3D6C8")
            )
            WidgetTheme.STEEL_BLUE -> ThemePalette(
                bgColor = Color.parseColor("#171D26"),
                leftCardColor = Color.parseColor("#252F3D"),
                afterCardColor = Color.parseColor("#212A37"),
                borderColor = Color.parseColor("#7D9EC9"),
                cardBorderColor = Color.parseColor("#708EB5"),
                accentColor = Color.parseColor("#88ACE0"),
                textTitle = Color.parseColor("#FFFFFF"),
                textPrimary = Color.parseColor("#EDF1F7"),
                textSecondary = Color.parseColor("#ADB7C6"),
                textMeta = Color.parseColor("#CFD8E5")
            )
            WidgetTheme.PINE_GREEN -> ThemePalette(
                bgColor = Color.parseColor("#17211C"),
                leftCardColor = Color.parseColor("#24342C"),
                afterCardColor = Color.parseColor("#202E27"),
                borderColor = Color.parseColor("#7BB092"),
                cardBorderColor = Color.parseColor("#6D9D82"),
                accentColor = Color.parseColor("#85BF9D"),
                textTitle = Color.parseColor("#FFFFFF"),
                textPrimary = Color.parseColor("#EDF5F0"),
                textSecondary = Color.parseColor("#AEBFB5"),
                textMeta = Color.parseColor("#CFDED5")
            )
            WidgetTheme.OLIVE -> ThemePalette(
                bgColor = Color.parseColor("#1F2117"),
                leftCardColor = Color.parseColor("#303324"),
                afterCardColor = Color.parseColor("#2B2E20"),
                borderColor = Color.parseColor("#ADB379"),
                cardBorderColor = Color.parseColor("#9AA06B"),
                accentColor = Color.parseColor("#BCC284"),
                textTitle = Color.parseColor("#FFFFFF"),
                textPrimary = Color.parseColor("#F4F5EC"),
                textSecondary = Color.parseColor("#BDBFA9"),
                textMeta = Color.parseColor("#DCDEC9")
            )
            WidgetTheme.TEAL -> ThemePalette(
                bgColor = Color.parseColor("#152123"),
                leftCardColor = Color.parseColor("#213437"),
                afterCardColor = Color.parseColor("#1D2E31"),
                borderColor = Color.parseColor("#6FAEB5"),
                cardBorderColor = Color.parseColor("#629BA1"),
                accentColor = Color.parseColor("#7BC0C7"),
                textTitle = Color.parseColor("#FFFFFF"),
                textPrimary = Color.parseColor("#ECF5F6"),
                textSecondary = Color.parseColor("#A9BEC1"),
                textMeta = Color.parseColor("#CBDFE2")
            )
            WidgetTheme.PLUM -> ThemePalette(
                bgColor = Color.parseColor("#1F1926"),
                leftCardColor = Color.parseColor("#31273B"),
                afterCardColor = Color.parseColor("#2C2335"),
                borderColor = Color.parseColor("#A98EC9"),
                cardBorderColor = Color.parseColor("#967DB3"),
                accentColor = Color.parseColor("#B99EE0"),
                textTitle = Color.parseColor("#FFFFFF"),
                textPrimary = Color.parseColor("#F3EEF7"),
                textSecondary = Color.parseColor("#BCB1C7"),
                textMeta = Color.parseColor("#D9CFE3")
            )
            WidgetTheme.BURGUNDY -> ThemePalette(
                bgColor = Color.parseColor("#26171A"),
                leftCardColor = Color.parseColor("#3B2429"),
                afterCardColor = Color.parseColor("#342024"),
                borderColor = Color.parseColor("#C9838D"),
                cardBorderColor = Color.parseColor("#B3737C"),
                accentColor = Color.parseColor("#DB909B"),
                textTitle = Color.parseColor("#FFFFFF"),
                textPrimary = Color.parseColor("#F7EDEF"),
                textSecondary = Color.parseColor("#C7B0B4"),
                textMeta = Color.parseColor("#E3CFD2")
            )
            WidgetTheme.DUSTY_ROSE -> ThemePalette(
                bgColor = Color.parseColor("#241B20"),
                leftCardColor = Color.parseColor("#382A32"),
                afterCardColor = Color.parseColor("#32252D"),
                borderColor = Color.parseColor("#C992A7"),
                cardBorderColor = Color.parseColor("#B38194"),
                accentColor = Color.parseColor("#DBA1B7"),
                textTitle = Color.parseColor("#FFFFFF"),
                textPrimary = Color.parseColor("#F7EEF2"),
                textSecondary = Color.parseColor("#C7B2BA"),
                textMeta = Color.parseColor("#E3D0D8")
            )
            WidgetTheme.SAND -> ThemePalette(
                bgColor = Color.parseColor("#221E18"),
                leftCardColor = Color.parseColor("#362F26"),
                afterCardColor = Color.parseColor("#302A22"),
                borderColor = Color.parseColor("#C7AC87"),
                cardBorderColor = Color.parseColor("#B09876"),
                accentColor = Color.parseColor("#D9BC94"),
                textTitle = Color.parseColor("#FFFFFF"),
                textPrimary = Color.parseColor("#F6F2EB"),
                textSecondary = Color.parseColor("#C4BAAF"),
                textMeta = Color.parseColor("#E0D7CC")
            )
        }
    }

    private fun resolveSystem(context: Context): ThemePalette {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return resolve(context, WidgetTheme.STANDARD)
        }

        val isDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        return if (isDark) {
            ThemePalette(
                bgColor = ContextCompat.getColor(context, android.R.color.system_neutral1_900),
                leftCardColor = ContextCompat.getColor(context, android.R.color.system_neutral1_800),
                afterCardColor = ContextCompat.getColor(context, android.R.color.system_neutral2_800),
                borderColor = ContextCompat.getColor(context, android.R.color.system_accent1_300),
                cardBorderColor = ContextCompat.getColor(context, android.R.color.system_accent2_300),
                accentColor = ContextCompat.getColor(context, android.R.color.system_accent1_200),
                textTitle = Color.parseColor("#FFFFFF"),
                textPrimary = ContextCompat.getColor(context, android.R.color.system_neutral1_50),
                textSecondary = ContextCompat.getColor(context, android.R.color.system_neutral2_200),
                textMeta = ContextCompat.getColor(context, android.R.color.system_neutral1_100)
            )
        } else {
            ThemePalette(
                bgColor = ContextCompat.getColor(context, android.R.color.system_neutral1_100),
                leftCardColor = ContextCompat.getColor(context, android.R.color.system_neutral1_50),
                afterCardColor = ContextCompat.getColor(context, android.R.color.system_neutral2_50),
                borderColor = ContextCompat.getColor(context, android.R.color.system_accent1_400),
                cardBorderColor = ContextCompat.getColor(context, android.R.color.system_accent2_300),
                accentColor = ContextCompat.getColor(context, android.R.color.system_accent1_700),
                textTitle = ContextCompat.getColor(context, android.R.color.system_neutral1_900),
                textPrimary = ContextCompat.getColor(context, android.R.color.system_neutral1_900),
                textSecondary = ContextCompat.getColor(context, android.R.color.system_neutral2_700),
                textMeta = ContextCompat.getColor(context, android.R.color.system_neutral1_800)
            )
        }
    }
}