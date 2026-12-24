package cn.edu.swun.swun_ehall.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import cn.edu.swun.swun_ehall.data.model.Lesson
import cn.edu.swun.swun_ehall.data.model.SchoolTerm
import cn.edu.swun.swun_ehall.data.model.buildScheduleTerms
import cn.edu.swun.swun_ehall.data.model.currentSchoolTerm
import cn.edu.swun.swun_ehall.data.session.Session
import cn.edu.swun.swun_ehall.ui.common.FeatureInlineNotice
import cn.edu.swun.swun_ehall.ui.common.FeatureLoadingPage
import java.time.LocalDate
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.GridView
import top.yukonga.miuix.kmp.icon.extended.ListView
import top.yukonga.miuix.kmp.icon.extended.Refresh
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

private data class SlotSelection(val week: Int, val lessons: List<Lesson>)

@Composable
fun ScheduleScreen(session: Session, onLessonTap: (Lesson, Int, LocalDate?) -> Unit) {
    val currentTerm = remember { currentSchoolTerm() }
    val selectedTerm = session.selectedScheduleTerm
    val isCurrentTerm = session.isCurrentScheduleTerm(selectedTerm)
    val terms = remember(session.studentId, session.profile.grade) {
        buildScheduleTerms(session.studentId, session.profile.grade)
    }
    val activeLessons = if (isCurrentTerm) session.schedule else session.termSchedule
    val activeError = if (isCurrentTerm) session.scheduleError else session.termScheduleError
    val activeTotal = if (isCurrentTerm) session.totalWeek else session.termTotalWeek
    val activeWeek1Monday = if (isCurrentTerm) session.week1Monday else session.termWeek1Monday

    val toneMap = remember(activeLessons.size, selectedTerm.xnm, selectedTerm.xqm) {
        buildLessonToneMap(activeLessons.toList())
    }

    var loading by remember {
        mutableStateOf(!session.demoMode && isCurrentTerm && session.schedule.isEmpty())
    }
    var listMode by rememberSaveable { mutableStateOf(false) }
    var termPickerOpen by remember { mutableStateOf(false) }
    var weekPickerOpen by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(session.loggedIn, session.demoMode) {
        if (!session.demoMode && isCurrentTerm && session.schedule.isEmpty()) {
            loading = true
            session.refreshSchedule()
            loading = false
        }
    }

    val maxW = remember(activeLessons.size, activeTotal) {
        val fromMask = activeLessons.maxOfOrNull { it.weeks.length } ?: 0
        maxOf(activeTotal, fromMask, 16)
    }
    val targetWeek = (if (isCurrentTerm) session.curWeek else session.termDefaultWeek).coerceIn(1, maxW)
    val pager = rememberPagerState(initialPage = targetWeek - 1) { maxW }
    val termKey = "${selectedTerm.xnm}-${selectedTerm.xqm}"
    var jumpedKey by remember { mutableStateOf("") }
    LaunchedEffect(termKey, activeLessons.size, targetWeek) {
        if (jumpedKey != termKey && (activeLessons.isNotEmpty() || !isCurrentTerm)) {
            pager.scrollToPage((targetWeek - 1).coerceIn(0, (maxW - 1).coerceAtLeast(0)))
            jumpedKey = termKey
        }
    }
    val week = pager.currentPage + 1
    var picking by remember { mutableStateOf<SlotSelection?>(null) }

    fun lessonDate(lesson: Lesson, slotWeek: Int): LocalDate? {
        if (!isCurrentTerm && activeWeek1Monday == null) return null
        val monday = mondayOfSchoolWeek(slotWeek, session.curWeek, activeWeek1Monday)
        return monday.plusDays((lesson.weekday - 1).toLong())
    }

    fun switchTerm(term: SchoolTerm) {
        termPickerOpen = false
        picking = null
        if (term.sameAs(selectedTerm)) return
        scope.launch {
            if (!session.demoMode) loading = true
            try {
                session.selectScheduleTerm(term)
            } finally {
                loading = false
            }
        }
    }

    val quickActionLabel = when {
        !isCurrentTerm -> "回本学期"
        week != targetWeek -> "回本周"
        else -> null
    }

    Scaffold { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .background(MiuixTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(bottom = padding.calculateBottomPadding()),
        ) {
            CompactScheduleHeader(
                week = week,
                canPrev = week > 1,
                canNext = week < maxW,
                termShortLabel = compactTermChip(selectedTerm),
                isCurrentTerm = isCurrentTerm,
                listMode = listMode,
                quickActionLabel = quickActionLabel,
                onPrevWeek = { scope.launch { pager.animateScrollToPage(week - 2) } },
                onNextWeek = { scope.launch { pager.animateScrollToPage(week) } },
                onPickWeek = { weekPickerOpen = true },
                onPickTerm = { termPickerOpen = true },
                onQuickAction = {
                    if (!isCurrentTerm) {
                        switchTerm(currentTerm)
                    } else {
                        scope.launch { pager.animateScrollToPage((targetWeek - 1).coerceIn(0, (maxW - 1).coerceAtLeast(0))) }
                    }
                },
                onToggleView = { listMode = !listMode },
                onRefresh = {
                    scope.launch {
                        loading = true
                        try {
                            if (isCurrentTerm) {
                                session.refreshSchedule()
                            } else {
                                session.refreshTermSchedule(selectedTerm)
                            }
                        } finally {
                            loading = false
                        }
                    }
                },
            )
            if (loading) {
                FeatureLoadingPage(androidx.compose.foundation.layout.PaddingValues(0.dp))
                return@Column
            }
            if (activeLessons.isNotEmpty()) activeError?.let { message ->
                FeatureInlineNotice(
                    title = "课表更新失败，正在显示上次数据",
                    summary = message,
                    tone = MiuixTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
            Box(Modifier.weight(1f).fillMaxSize()) {
                when {
                    activeLessons.isEmpty() -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                activeError ?: if (isCurrentTerm) "本学期暂无课表" else "${selectedTerm.label} 暂无课表",
                                modifier = Modifier.padding(24.dp),
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                    else -> {
                        HorizontalPager(
                            state = pager,
                            modifier = Modifier.fillMaxSize(),
                        ) { page ->
                            val w = page + 1
                            val lessons = activeLessons.filter { it.inWeek(w) }
                            if (listMode) {
                                ScheduleList(
                                    lessons = lessons,
                                    toneMap = toneMap,
                                    week = w,
                                    curWeek = session.curWeek,
                                    week1Monday = activeWeek1Monday,
                                    isCurrentTerm = isCurrentTerm,
                                    onLessonTap = { onLessonTap(it, w, lessonDate(it, w)) },
                                )
                            } else {
                                CourseTable(
                                    lessons = lessons,
                                    toneMap = toneMap,
                                    week = w,
                                    curWeek = session.curWeek,
                                    week1Monday = activeWeek1Monday,
                                    isCurrentTerm = isCurrentTerm,
                                    choices = if (isCurrentTerm) session.slotPicks else null,
                                    onLessonTap = { onLessonTap(it, w, lessonDate(it, w)) },
                                    onConflictTap = { picking = SlotSelection(w, it) },
                                )
                            }
                        }
                    }
                }
                picking?.let { (slotWeek, group) ->
                    val selected = if (isCurrentTerm) session.slotPicks.chosen(slotWeek, group) else null
                    Box(
                        Modifier
                            .fillMaxSize()
                            .zIndex(2f)
                            .background(Color.Black.copy(alpha = 0.35f))
                            .clickable { picking = null },
                        contentAlignment = Alignment.Center,
                    ) {
                        Card(
                            modifier = Modifier
                                .padding(28.dp)
                                .fillMaxWidth()
                                .clickable { },
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text("该时段有 ${group.size} 门课", style = MiuixTheme.textStyles.title3)
                                Text(
                                    if (isCurrentTerm) {
                                        "选一门后所有周的课表、今日课程和打卡都用这门。长按格子可再改。"
                                    } else {
                                        "历史学期该时段有多门课程，点击任意一门查看详情。"
                                    },
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                                Spacer(Modifier.height(8.dp))
                                group.forEach { l ->
                                    val on = selected == l
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                            .clickable {
                                                if (isCurrentTerm) {
                                                    session.pickSlot(slotWeek, group, l)
                                                }
                                                picking = null
                                                if (!isCurrentTerm || selected == null) {
                                                    onLessonTap(l, slotWeek, lessonDate(l, slotWeek))
                                                }
                                            },
                                    ) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text(if (on) "已选 · ${l.name}" else l.name)
                                            Text(
                                                listOf(
                                                    l.teacher,
                                                    l.room,
                                                    "第${l.start}-${l.end}节",
                                                ).filter { it.isNotBlank() }.joinToString(" · "),
                                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (weekPickerOpen) {
        WeekPickerDialog(
            maxWeek = maxW,
            selectedWeek = week,
            currentWeek = if (isCurrentTerm) targetWeek else -1,
            onSelect = { w ->
                weekPickerOpen = false
                scope.launch { pager.animateScrollToPage((w - 1).coerceIn(0, (maxW - 1).coerceAtLeast(0))) }
            },
            onDismiss = { weekPickerOpen = false },
        )
    }

    if (termPickerOpen) {
        WindowDialog(
            show = true,
            title = "选择学期",
            onDismissRequest = { termPickerOpen = false },
        ) {
            val cs = MiuixTheme.colorScheme
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    terms.forEachIndexed { index, term ->
                        if (index > 0) HorizontalDivider()
                        val selected = term.sameAs(selectedTerm)
                        val isNow = term.sameAs(currentTerm)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { switchTerm(term) }
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                term.label,
                                color = if (selected) cs.primary else cs.onBackground,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f),
                            )
                            if (isNow) {
                                Text(
                                    "当前",
                                    color = cs.primary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(end = if (selected) 8.dp else 0.dp),
                                )
                            }
                            if (selected) {
                                Text("✓", color = cs.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                TextButton(
                    text = "取消",
                    onClick = { termPickerOpen = false },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CompactScheduleHeader(
    week: Int,
    canPrev: Boolean,
    canNext: Boolean,
    termShortLabel: String,
    isCurrentTerm: Boolean,
    listMode: Boolean,
    quickActionLabel: String?,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onPickWeek: () -> Unit,
    onPickTerm: () -> Unit,
    onQuickAction: () -> Unit,
    onToggleView: () -> Unit,
    onRefresh: () -> Unit,
) {
    val cs = MiuixTheme.colorScheme
    val iconTint = cs.onBackground.copy(alpha = 0.78f)
    Row(
        Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(start = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 28.dp, height = 34.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(enabled = canPrev, onClick = onPrevWeek),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "‹",
                color = if (canPrev) cs.onBackground.copy(alpha = 0.75f) else cs.onSurfaceVariantSummary.copy(alpha = 0.3f),
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal,
            )
        }
        Box(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onPickWeek)
                .padding(horizontal = 4.dp, vertical = 4.dp),
        ) {
            Text(
                "第${week}周",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = cs.onBackground,
            )
        }
        Box(
            Modifier
                .size(width = 28.dp, height = 34.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(enabled = canNext, onClick = onNextWeek),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "›",
                color = if (canNext) cs.onBackground.copy(alpha = 0.75f) else cs.onSurfaceVariantSummary.copy(alpha = 0.3f),
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal,
            )
        }
        Spacer(Modifier.width(4.dp))
        Row(
            Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    if (isCurrentTerm) cs.surfaceVariant.copy(alpha = 0.75f)
                    else cs.primary.copy(alpha = 0.12f),
                )
                .clickable(onClick = onPickTerm)
                .padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                termShortLabel,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = if (isCurrentTerm) cs.onBackground.copy(alpha = 0.78f) else cs.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                " ▾",
                fontSize = 11.sp,
                color = if (isCurrentTerm) cs.onSurfaceVariantSummary else cs.primary,
            )
        }
        Spacer(Modifier.weight(1f))
        if (quickActionLabel != null) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(cs.primary.copy(alpha = 0.12f))
                    .clickable(onClick = onQuickAction)
                    .padding(horizontal = 9.dp, vertical = 5.dp),
            ) {
                Text(
                    quickActionLabel,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.primary,
                )
            }
            Spacer(Modifier.width(4.dp))
        }
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggleView),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (listMode) MiuixIcons.GridView else MiuixIcons.ListView,
                contentDescription = if (listMode) "切换到网格视图" else "切换到列表视图",
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .clickable(onClick = onRefresh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = MiuixIcons.Refresh,
                contentDescription = "刷新",
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun WeekPickerDialog(
    maxWeek: Int,
    selectedWeek: Int,
    currentWeek: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MiuixTheme.colorScheme
    WindowDialog(
        show = true,
        title = "选择周次",
        onDismissRequest = onDismiss,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = 340.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val weeks = (1..maxWeek).toList()
            weeks.chunked(4).forEach { rowWeeks ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowWeeks.forEach { w ->
                        val selected = w == selectedWeek
                        val isNow = w == currentWeek
                        Box(
                            Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        selected -> cs.primary
                                        isNow -> cs.primary.copy(alpha = 0.12f)
                                        else -> cs.surfaceVariant.copy(alpha = 0.65f)
                                    },
                                )
                                .clickable { onSelect(w) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "第${w}周",
                                    fontSize = 13.sp,
                                    fontWeight = if (selected || isNow) FontWeight.SemiBold else FontWeight.Normal,
                                    color = when {
                                        selected -> cs.onPrimary
                                        isNow -> cs.primary
                                        else -> cs.onBackground
                                    },
                                )
                                if (isNow) {
                                    Text(
                                        "本周",
                                        fontSize = 9.sp,
                                        color = if (selected) cs.onPrimary.copy(alpha = 0.9f) else cs.primary,
                                    )
                                }
                            }
                        }
                    }
                    repeat(4 - rowWeeks.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            TextButton(
                text = "取消",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun compactTermChip(term: SchoolTerm): String {
    val y = term.xnm.toIntOrNull() ?: return term.shortLabel
    val y1 = y % 100
    val y2 = (y + 1) % 100
    val season = when (cn.edu.swun.swun_ehall.data.model.normalizeXqm(term.xqm)) {
        "12" -> "春"
        "16" -> "夏"
        else -> "秋"
    }
    return "%02d-%02d %s".format(y1, y2, season)
}
