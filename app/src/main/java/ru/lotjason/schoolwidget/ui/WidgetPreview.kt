package ru.lotjason.schoolwidget.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.lotjason.schoolwidget.DayLineKind
import ru.lotjason.schoolwidget.R
import ru.lotjason.schoolwidget.WidgetUiState
import ru.lotjason.schoolwidget.readableAccentHex

private val GRAY = Color(0xFFC7CED8)
private val PAST = Color(0xFFAAAAAA)

@Composable
fun WidgetPreview(
    state: WidgetUiState,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val accent = if (state.monochrome) {
        Color.White
    } else {
        Color(android.graphics.Color.parseColor(readableAccentHex(state.accentHex)))
    }
    val tint = accent.copy(alpha = 0.15f)

    Box(
        modifier = modifier
            .height(if (compact) 122.dp else 160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0D172C), Color(0xFF142845), Color(0xFF245270)),
                ),
            ),
    ) {
        Image(
            painter = painterResource(R.drawable.winter_scene),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(if (compact) 26.dp else 34.dp),
            contentScale = ContentScale.FillBounds,
        )

        Column(modifier = Modifier.fillMaxSize().padding(if (compact) 8.dp else 10.dp)) {
            when {
                !state.configured -> SetupPreview(accent)
                state.dayOff -> DayOffPreview(state, compact, accent)
                else -> LessonPreview(state, compact, accent, tint)
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun SetupPreview(accent: Color) {
    Text("Расписание", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
    Text("Нажмите, чтобы добавить уроки", color = accent, fontSize = 12.sp)
}

@Composable
private fun DayOffPreview(state: WidgetUiState, compact: Boolean, accent: Color) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                state.title,
                color = Color.White,
                fontSize = if (compact) 16.sp else 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(if (compact) 4.dp else 10.dp))
            Image(
                painter = painterResource(R.drawable.couch_scene),
                contentDescription = null,
                modifier = Modifier.size(
                    if (compact) 55.dp else 100.dp,
                    if (compact) 40.dp else 72.dp,
                ),
                colorFilter = ColorFilter.tint(accent),
            )
        }
    }
}

@Composable
private fun LessonPreview(
    state: WidgetUiState,
    compact: Boolean,
    accent: Color,
    tint: Color,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .background(accent, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        state.badge,
                        color = Color(0xFF0D172C),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(state.timeLabel, color = GRAY, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                state.title,
                color = Color.White,
                fontSize = if (compact) 17.sp else 21.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            if (state.room != null) {
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_pin),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        colorFilter = ColorFilter.tint(accent),
                    )
                    Spacer(Modifier.width(3.dp))
                    Text("Каб. ${state.room}", color = GRAY, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(if (state.near) 42.dp else 48.dp, 40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.near) {
                        Image(
                            painter = painterResource(R.drawable.ring),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            colorFilter = ColorFilter.tint(accent),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (!state.near) {
                            Text("До урока", color = GRAY, fontSize = 9.sp)
                        }
                        Text(
                            state.timerText,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(state.nextLabel, color = GRAY, fontSize = 10.sp)
                    Text(
                        state.nextSubject,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        if (!compact) {
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                state.list.forEach { line ->
                    val selected = line.kind == DayLineKind.CURRENT
                    val shade = when (line.kind) {
                        DayLineKind.PAST -> PAST
                        DayLineKind.CURRENT -> accent
                        else -> Color.White
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(
                                if (selected) tint else Color.Transparent,
                                RoundedCornerShape(6.dp),
                            )
                            .padding(horizontal = 4.dp, vertical = if (selected) 3.dp else 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            line.number,
                            color = if (selected) accent else GRAY,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            line.name,
                            color = shade,
                            fontSize = 11.sp,
                            fontWeight = if (selected || line.kind == DayLineKind.NEXT) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Medium
                            },
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(4.dp))
                        if (line.room != null) {
                            Text(line.room, color = shade, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}
