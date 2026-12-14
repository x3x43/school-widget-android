package ru.lotjason.schoolwidget.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.background
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import ru.lotjason.schoolwidget.DayLine
import ru.lotjason.schoolwidget.DayLineKind
import ru.lotjason.schoolwidget.MainActivity
import ru.lotjason.schoolwidget.Prefs
import ru.lotjason.schoolwidget.R
import ru.lotjason.schoolwidget.WidgetUiState
import ru.lotjason.schoolwidget.buildUiState
import ru.lotjason.schoolwidget.readableAccentHex
import kotlin.math.roundToInt

class SchoolWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = Prefs(context)
        val state = buildUiState(
            now = System.currentTimeMillis(),
            parsed = prefs.parsedWeek(),
            accentHex = prefs.accent,
            monochrome = prefs.monochrome,
        )
        provideContent {
            val compact = LocalSize.current.width < 190.dp
            SchoolWidgetContent(state, compact)
        }
    }
}

private val WHITE = ColorProvider(Color.White)
private val GRAY = ColorProvider(Color(0xFFC7CED8))
private val PAST = ColorProvider(Color(0xFFAAAAAA))
private val SKY = ColorProvider(Color(0xFF0D172C))
private val TRANSPARENT = ColorProvider(Color.Transparent)

private fun color(hex: String, alpha: Float = 1f): ColorProvider {
    val argb = android.graphics.Color.parseColor(hex)
    return ColorProvider(
        Color(
            red = android.graphics.Color.red(argb),
            green = android.graphics.Color.green(argb),
            blue = android.graphics.Color.blue(argb),
            alpha = (android.graphics.Color.alpha(argb) * alpha).roundToInt(),
        ),
    )
}

@androidx.compose.runtime.Composable
private fun Label(
    text: String,
    size: Int,
    bold: Boolean,
    color: ColorProvider,
    modifier: GlanceModifier = GlanceModifier,
) {
    Text(
        text = text,
        modifier = modifier,
        maxLines = 1,
        style = TextStyle(
            fontSize = size.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = color,
        ),
    )
}

@androidx.compose.runtime.Composable
private fun SchoolWidgetContent(state: WidgetUiState, compact: Boolean) {
    val accent = if (state.monochrome) WHITE else color(readableAccentHex(state.accentHex))
    val tint = if (state.monochrome) color("#D0D0D0", 0.15f) else color(state.accentHex, 0.15f)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Image(
            provider = ImageProvider(R.drawable.bg_sky),
            contentDescription = null,
            modifier = GlanceModifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )

        Column(modifier = GlanceModifier.fillMaxSize().padding(7.dp)) {
            when {
                !state.configured -> SetupContent(accent)
                state.dayOff -> DayOffContent(compact, accent)
                else -> LessonContent(state, compact, accent, tint)
            }

            Spacer(GlanceModifier.defaultWeight())
            Image(
                provider = ImageProvider(R.drawable.winter_scene),
                contentDescription = null,
                modifier = GlanceModifier.fillMaxWidth().height(24.dp),
                contentScale = ContentScale.FillBounds,
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun SetupContent(accent: ColorProvider) {
    Label("Расписание", 17, true, WHITE)
    Spacer(GlanceModifier.height(6.dp))
    Label(
        text = "Нажмите, чтобы добавить уроки",
        size = 12,
        bold = false,
        color = accent,
        modifier = GlanceModifier.fillMaxWidth(),
    )
}

@androidx.compose.runtime.Composable
private fun DayOffContent(compact: Boolean, accent: ColorProvider) {
    Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Label("Выходной", if (compact) 17 else 28, true, WHITE)
            Spacer(GlanceModifier.height(if (compact) 4.dp else 12.dp))
            Image(
                provider = ImageProvider(R.drawable.couch_scene),
                contentDescription = null,
                modifier = GlanceModifier.size(
                    if (compact) 55.dp else 100.dp,
                    if (compact) 40.dp else 72.dp,
                ),
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(accent),
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun LessonContent(
    state: WidgetUiState,
    compact: Boolean,
    accent: ColorProvider,
    tint: ColorProvider,
) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = GlanceModifier.defaultWeight()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = GlanceModifier
                        .background(accent)
                        .padding(start = 6.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                ) {
                    Label(state.badge, 10, true, SKY)
                }
                Spacer(GlanceModifier.width(6.dp))
                Label(state.timeLabel, 11, true, GRAY)
            }

            Spacer(GlanceModifier.height(3.dp))
            Label(state.title, if (compact) 18 else 21, true, WHITE)

            if (state.room != null) {
                Spacer(GlanceModifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_pin),
                        contentDescription = null,
                        modifier = GlanceModifier.size(12.dp),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(accent),
                    )
                    Spacer(GlanceModifier.width(3.dp))
                    Label("Каб. ${state.room}", 12, false, GRAY)
                }
            }

            Spacer(GlanceModifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = GlanceModifier.size(if (state.near) 44.dp else 54.dp, 42.dp)) {
                    if (state.near) {
                        Image(
                            provider = ImageProvider(R.drawable.ring),
                            contentDescription = null,
                            modifier = GlanceModifier.size(42.dp),
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.tint(accent),
                        )
                    }
                    Column(
                        modifier = GlanceModifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!state.near) Label("До урока", 9, false, GRAY)
                        Label(state.timerText, if (state.near) 10 else 11, true, WHITE)
                    }
                }
                Spacer(GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Label(state.nextLabel, 10, false, GRAY)
                    Spacer(GlanceModifier.height(1.dp))
                    Label(state.nextSubject, 12, true, WHITE)
                }
            }
        }

        if (!compact) {
            Spacer(GlanceModifier.width(14.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                state.list.forEachIndexed { index, line ->
                    DayLineRow(line, accent, tint)
                    if (index < state.list.lastIndex) Spacer(GlanceModifier.height(1.dp))
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun DayLineRow(line: DayLine, accent: ColorProvider, tint: ColorProvider) {
    val selected = line.kind == DayLineKind.CURRENT
    val shade = when (line.kind) {
        DayLineKind.PAST -> PAST
        DayLineKind.CURRENT -> accent
        else -> WHITE
    }
    val extra = if (selected) 2.dp else 0.dp
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(
                start = 5.dp,
                end = 5.dp,
                top = extra,
                bottom = extra,
            )
            .background(if (selected) tint else TRANSPARENT),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Label(line.number, 10, selected, if (selected) accent else GRAY)
        Spacer(GlanceModifier.width(6.dp))
        Label(
            text = line.name,
            size = 11,
            bold = selected || line.kind == DayLineKind.NEXT,
            color = shade,
            modifier = GlanceModifier.defaultWeight(),
        )
        Spacer(GlanceModifier.width(4.dp))
        if (line.room != null) Label(line.room, 10, selected, shade)
    }
}
