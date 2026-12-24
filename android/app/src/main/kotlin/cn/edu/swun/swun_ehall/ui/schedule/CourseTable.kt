@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package cn.edu.swun.swun_ehall.ui.schedule

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.edu.swun.swun_ehall.data.model.Lesson
import cn.edu.swun.swun_ehall.data.model.kPeriodTimes
import cn.edu.swun.swun_ehall.data.session.SlotChoiceStore
import java.time.LocalDate
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal data class LessonTone(
    val lightBg: Color,
    val lightInk: Color,
    val accent: Color,
)

private val LessonPalette = listOf(
    LessonTone(Color(0xFFFDECEF), Color(0xFF8E1D31), Color(0xFFD6455D)), // 绯红
    LessonTone(Color(0xFFE7F5EE), Color(0xFF1D5E43), Color(0xFF2F9E6E)), // 青松
    LessonTone(Color(0xFFE9F1FD), Color(0xFF1F4E8C), Color(0xFF3B82D6)), // 雾蓝
    LessonTone(Color(0xFFFDF3E3), Color(0xFF854E0E), Color(0xFFD98A2B)), // 琥珀
    LessonTone(Color(0xFFF1ECFC), Color(0xFF52308C), Color(0xFF7E57C2)), // 丁香
    LessonTone(Color(0xFFE5F5F5), Color(0xFF165A5E), Color(0xFF2A9D9F)), // 碧青
    LessonTone(Color(0xFFFDEEE7), Color(0xFF8E3C1A), Color(0xFFE06D44)), // 珊瑚
    LessonTone(Color(0xFFECEFFD), Color(0xFF2D3E8A), Color(0xFF5267C7)), // 靛蓝
    LessonTone(Color(0xFFF9EBF4), Color(0xFF7E245E), Color(0xFFC24D94)), // 莓紫
    LessonTone(Color(0xFFEFF4E5), Color(0xFF465B1C), Color(0xFF7CA034)), // 橄榄
)

private val DayNames = listOf("", "周一", "周二", "周三", "周四", "周五", "周六", "周日")
private val PeriodH = 60.dp
private val TimeW = 38.dp
private val HeadH = 48.dp

/** Assigns distinct, stable tones per unique course name in the active semester. */
internal fun buildLessonToneMap(allLessons: List<Lesson>): Map<String, LessonTone> {
    val names = allLessons.map { it.name }.distinct().sorted()
    val out = HashMap<String, LessonTone>(names.size)
    names.forEachIndexed { index, name ->
        out[name] = LessonPalette[index % LessonPalette.size]
    }
    return out
}

internal fun fallbackLessonTone(name: String): LessonTone {
    var h = 0
    for (c in name) h = (h * 31 + c.code) and 0x7fffffff
    return LessonPalette[h % LessonPalette.size]
}

fun mondayOfSchoolWeek(week: Int, curWeek: Int, week1Monday: LocalDate? = null): LocalDate {
    if (week1Monday != null) return week1Monday.plusDays(7L * (week - 1))
    val n = LocalDate.now()
    val thisMonday = n.minusDays((n.dayOfWeek.value - 1).toLong())
    return thisMonday.plusDays(7L * (week - curWeek))
}

@Composable
private fun NameLabel(name: String, maxHeight: Dp, color: Color) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val maxH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val maxW = constraints.maxWidth.coerceAtLeast(1)
        var size = 11.5f
        var lines = 1
        var layout = measurer.measure(
            text = name,
            style = TextStyle(fontSize = size.sp, lineHeight = (size + 2f).sp, fontWeight = FontWeight.SemiBold),
            overflow = TextOverflow.Clip,
            softWrap = true,
            maxLines = 1,
            constraints = Constraints(maxWidth = maxW),
        )
        while (size >= 8.5f) {
            val linePx = with(density) { (size + 2f).sp.toPx() }.coerceAtLeast(1f)
            lines = (maxH / linePx).toInt().coerceIn(1, 10)
            layout = measurer.measure(
                text = name,
                style = TextStyle(fontSize = size.sp, lineHeight = (size + 2f).sp, fontWeight = FontWeight.SemiBold),
                overflow = TextOverflow.Clip,
                softWrap = true,
                maxLines = lines,
                constraints = Constraints(maxWidth = maxW),
            )
            if (!layout.hasVisualOverflow) break
            size -= 0.5f
        }
        Text(
            name,
            color = color,
            fontSize = size.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = (size + 2f).sp,
            maxLines = lines,
            overflow = if (layout.hasVisualOverflow) TextOverflow.Ellipsis else TextOverflow.Clip,
            softWrap = true,
        )
    }
}

@Composable
private fun RoomLabel(room: String, color: Color) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val maxW = constraints.maxWidth.coerceAtLeast(1)
        var size = 9.5f
        var layout = measurer.measure(
            text = room,
            style = TextStyle(fontSize = size.sp, lineHeight = (size + 1.5f).sp, fontWeight = FontWeight.Medium),
            overflow = TextOverflow.Clip,
            softWrap = false,
            maxLines = 1,
            constraints = Constraints(maxWidth = maxW),
        )
        while (layout.hasVisualOverflow && size > 7.5f) {
            size -= 0.5f
            layout = measurer.measure(
                text = room,
                style = TextStyle(fontSize = size.sp, lineHeight = (size + 1.5f).sp, fontWeight = FontWeight.Medium),
                overflow = TextOverflow.Clip,
                softWrap = false,
                maxLines = 1,
                constraints = Constraints(maxWidth = maxW),
            )
        }
        Text(
            room,
            color = color,
            fontSize = size.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = (size + 1.5f).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            softWrap = false,
        )
    }
}

fun maxPeriodOf(lessons: List<Lesson>): Int {
    var n = kPeriodTimes.size.coerceAtLeast(10)
    for (l in lessons) if (l.end > n) n = l.end
    return n.coerceIn(1, 16)
}

@Composable
internal fun CourseTable(
    lessons: List<Lesson>,
    toneMap: Map<String, LessonTone>,
    week: Int,
    curWeek: Int,
    week1Monday: LocalDate? = null,
    isCurrentTerm: Boolean = true,
    choices: SlotChoiceStore? = null,
    onLessonTap: (Lesson) -> Unit,
    onConflictTap: (List<Lesson>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val periods = remember(lessons) { maxPeriodOf(lessons) }
    val pickRev = choices?.generation ?: 0
    val monday = remember(week, curWeek, week1Monday, isCurrentTerm) {
        if (isCurrentTerm || week1Monday != null) mondayOfSchoolWeek(week, curWeek, week1Monday) else null
    }
    val today = LocalDate.now()
    val todayDayIndex = remember(monday, today, isCurrentTerm) {
        if (!isCurrentTerm || monday == null) -1
        else (1..7).firstOrNull { monday.plusDays((it - 1).toLong()) == today } ?: -1
    }
    val colors = MiuixTheme.colorScheme
    val dark = colors.background.luminance() < 0.5f
    val ink = colors.onBackground
    val lineSoft = ink.copy(alpha = if (dark) 0.08f else 0.055f)
    val lineSection = ink.copy(alpha = if (dark) 0.14f else 0.11f)
    val todayTint = colors.primary.copy(alpha = if (dark) 0.08f else 0.04f)
    val muted = colors.onSurfaceVariantSummary
    val primary = colors.primary
    val onPrimary = colors.onPrimary
    val density = LocalDensity.current
    val teacherHeight = with(density) { 12.sp.toDp() }
    val roomHeight = with(density) { 12.sp.toDp() }

    Column(modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(HeadH)
                .padding(end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(TimeW), contentAlignment = Alignment.Center) {
                if (monday != null) {
                    Text(
                        "${monday.monthValue}月",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = muted,
                    )
                }
            }
            (1..7).forEach { d ->
                val date = monday?.plusDays((d - 1).toLong())
                val active = d == todayDayIndex
                Box(
                    Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .then(if (active) Modifier.background(primary) else Modifier)
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            DayNames[d],
                            fontSize = 11.5.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (active) onPrimary else ink.copy(alpha = 0.78f),
                        )
                        if (date != null) {
                            Text(
                                "${date.monthValue}/${date.dayOfMonth}",
                                fontSize = 9.5.sp,
                                fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                                color = if (active) onPrimary.copy(alpha = 0.92f) else muted,
                            )
                        }
                    }
                }
            }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(PeriodH * periods)
                    .padding(end = 2.dp),
            ) {
                Column(Modifier.width(TimeW).fillMaxHeight()) {
                    val byIndex = kPeriodTimes.associate { it.first to it.second }
                    (1..periods).forEach { p ->
                        val t = byIndex[p]
                        Column(
                            Modifier
                                .width(TimeW)
                                .height(PeriodH)
                                .padding(horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                "$p",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ink.copy(alpha = 0.82f),
                            )
                            if (t != null) {
                                Text(t.first, fontSize = 8.5.sp, color = muted.copy(alpha = 0.85f), lineHeight = 10.sp)
                                Text(t.second, fontSize = 8.5.sp, color = muted.copy(alpha = 0.65f), lineHeight = 10.sp)
                            }
                        }
                    }
                }
                BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                    val colW = maxWidth / 7
                    Canvas(Modifier.fillMaxSize()) {
                        val cw = size.width / 7f
                        val ph = size.height / periods
                        if (todayDayIndex in 1..7) {
                            drawRect(
                                color = todayTint,
                                topLeft = Offset((todayDayIndex - 1) * cw, 0f),
                                size = Size(cw, size.height),
                            )
                        }
                        for (p in 0..periods) {
                            val y = p * ph
                            val isBreak = p == 4 || p == 8
                            drawLine(
                                color = if (isBreak) lineSection else lineSoft,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = if (isBreak) 1.5f else 1f,
                            )
                        }
                    }
                    (1..7).forEach { day ->
                        val groups = remember(day, lessons, pickRev) {
                            groupDayLessons(lessons.filter { it.weekday == day })
                        }
                        groups.forEach { group ->
                            val chosen = if (group.size <= 1) {
                                group.firstOrNull()
                            } else {
                                choices?.chosen(week, group)
                            }
                            val conflict = group.size > 1
                            val l = chosen
                            val start = l?.start ?: group.minOf { it.start }
                            val span = l?.span ?: (group.maxOf { it.end } - start + 1)
                            val tone = l?.let { toneMap[it.name] ?: fallbackLessonTone(it.name) }
                            val fill = tone?.let {
                                if (dark) lerp(colors.surfaceVariant, it.accent, 0.24f) else it.lightBg
                            }
                            val borderColor = tone?.let {
                                it.accent.copy(alpha = if (dark) 0.36f else 0.22f)
                            }
                            val titleColor = tone?.let {
                                if (dark) lerp(Color.White, it.lightBg, 0.35f) else it.lightInk
                            } ?: ink
                            val subColor = titleColor.copy(alpha = if (dark) 0.78f else 0.72f)
                            val shape = RoundedCornerShape(10.dp)
                            Box(
                                Modifier
                                    .offset(
                                        x = colW * (day - 1) + 2.dp,
                                        y = PeriodH * (start - 1) + 2.dp,
                                    )
                                    .width(colW - 4.dp)
                                    .height(PeriodH * span - 4.dp)
                                    .clip(shape)
                                    .then(
                                        if (fill != null && borderColor != null) {
                                            Modifier
                                                .background(fill)
                                                .border(0.6.dp, borderColor, shape)
                                        } else {
                                            Modifier
                                                .background(primary.copy(alpha = if (dark) 0.14f else 0.08f))
                                                .border(1.dp, primary.copy(alpha = 0.45f), shape)
                                        },
                                    )
                                    .combinedClickable(
                                        onClick = {
                                            if (l == null) onConflictTap(group) else onLessonTap(l)
                                        },
                                        onLongClick = { if (conflict) onConflictTap(group) },
                                    )
                                    .padding(horizontal = 5.dp, vertical = 5.dp),
                            ) {
                                if (l == null) {
                                    Column(
                                        Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            "${group.size} 门重课",
                                            color = primary,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            "点按选择",
                                            color = muted,
                                            fontSize = 9.sp,
                                            modifier = Modifier.padding(top = 2.dp),
                                        )
                                    }
                                } else {
                                    Column(Modifier.fillMaxSize()) {
                                        val reserved = 6.dp +
                                            (if (l.teacher.isNotEmpty()) teacherHeight else 0.dp) +
                                            (if (l.room.isNotEmpty()) roomHeight else 0.dp)
                                        val displayName = if (conflict) "${l.name} +${group.size - 1}" else l.name
                                        NameLabel(
                                            name = displayName,
                                            maxHeight = (PeriodH * span - 14.dp - reserved).coerceAtLeast(16.dp),
                                            color = titleColor,
                                        )
                                        Spacer(Modifier.weight(1f))
                                        if (l.teacher.isNotEmpty()) {
                                            Text(
                                                l.teacher,
                                                color = subColor,
                                                fontSize = 9.5.sp,
                                                lineHeight = 11.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        if (l.room.isNotEmpty()) {
                                            RoomLabel(
                                                room = "@${l.room}",
                                                color = subColor,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun groupDayLessons(dayLessons: List<Lesson>): List<List<Lesson>> {
    if (dayLessons.isEmpty()) return emptyList()
    val used = BooleanArray(dayLessons.size)
    val out = mutableListOf<List<Lesson>>()
    for (i in dayLessons.indices) {
        if (used[i]) continue
        val cluster = mutableListOf(dayLessons[i])
        used[i] = true
        var grew = true
        while (grew) {
            grew = false
            for (j in dayLessons.indices) {
                if (used[j]) continue
                if (cluster.any { SlotChoiceStore.overlap(it, dayLessons[j]) }) {
                    cluster.add(dayLessons[j])
                    used[j] = true
                    grew = true
                }
            }
        }
        out.add(cluster.sortedWith(compareBy({ it.start }, { it.name }, { it.teacher })))
    }
    return out
}
