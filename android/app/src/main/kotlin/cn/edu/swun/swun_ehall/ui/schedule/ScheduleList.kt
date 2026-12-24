package cn.edu.swun.swun_ehall.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.edu.swun.swun_ehall.data.model.Lesson
import java.time.LocalDate
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun ScheduleList(
    lessons: List<Lesson>,
    toneMap: Map<String, LessonTone>,
    week: Int,
    curWeek: Int,
    week1Monday: LocalDate?,
    isCurrentTerm: Boolean = true,
    onLessonTap: (Lesson) -> Unit,
) {
    val sorted = remember(lessons) { lessons.sortedWith(compareBy({ it.weekday }, { it.start }, { it.name })) }
    if (sorted.isEmpty()) {
        Text(
            "本周没有课",
            modifier = Modifier.fillMaxSize().padding(top = 72.dp),
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
        )
        return
    }
    val cs = MiuixTheme.colorScheme
    val dark = cs.background.luminance() < 0.5f
    val monday = remember(week, curWeek, week1Monday, isCurrentTerm) {
        if (isCurrentTerm || week1Monday != null) mondayOfSchoolWeek(week, curWeek, week1Monday) else null
    }
    val today = LocalDate.now()
    val days = remember(sorted) { sorted.groupBy { it.weekday }.toSortedMap().toList() }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        items(days, key = { it.first }) { (weekday, dayLessons) ->
            val date = monday?.plusDays((weekday - 1).toLong())
            val isToday = isCurrentTerm && date == today
            val title = if (date != null) {
                "${dayName(weekday)}  ${date.monthValue}月${date.dayOfMonth}日"
            } else {
                dayName(weekday)
            }
            Row(
                Modifier.padding(top = 14.dp, bottom = 7.dp, start = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    color = if (isToday) cs.primary else cs.onBackground,
                )
                if (isToday) {
                    Text(
                        "今天",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onPrimary,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(cs.primary)
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                dayLessons.forEachIndexed { index, lesson ->
                    if (index > 0) HorizontalDivider()
                    val tone = toneMap[lesson.name] ?: fallbackLessonTone(lesson.name)
                    val badgeBg = if (dark) lerp(cs.surfaceVariant, tone.accent, 0.28f) else tone.lightBg
                    val badgeInk = if (dark) lerp(Color.White, tone.lightBg, 0.35f) else tone.lightInk
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onLessonTap(lesson) }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .width(3.5.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(tone.accent),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(lesson.name, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
                            val detail = listOf(lesson.teacher, lesson.room.takeIf { it.isNotBlank() }?.let { "@$it" }.orEmpty())
                                .filter { it.isNotBlank() }
                                .joinToString(" · ")
                            if (detail.isNotEmpty()) {
                                Text(
                                    detail,
                                    color = cs.onSurfaceVariantSummary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 3.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "第${lesson.start}-${lesson.end}节",
                            color = badgeInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(badgeBg)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

private fun dayName(day: Int): String =
    listOf("", "周一", "周二", "周三", "周四", "周五", "周六", "周日").getOrElse(day) { "" }
