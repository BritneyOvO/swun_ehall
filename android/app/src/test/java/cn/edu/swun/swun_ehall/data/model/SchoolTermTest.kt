package cn.edu.swun.swun_ehall.data.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SchoolTermTest {
    @Test fun currentTermFollowsAcademicYearBoundaries() {
        assertEquals(SchoolTerm("2026", "3"), currentSchoolTerm(LocalDate.of(2027, 1, 15)))
        assertEquals(SchoolTerm("2026", "12"), currentSchoolTerm(LocalDate.of(2027, 2, 1)))
        assertEquals(SchoolTerm("2026", "12"), currentSchoolTerm(LocalDate.of(2027, 7, 31)))
        assertEquals(SchoolTerm("2027", "3"), currentSchoolTerm(LocalDate.of(2027, 8, 1)))
    }

    @Test fun buildScheduleTermsListsCurrentAndPastTermsWithoutAllOption() {
        val terms = buildScheduleTerms("202430000001", "2024", LocalDate.of(2026, 12, 9))
        assertFalse(terms.any { it.isAll })
        assertEquals(
            listOf(
                SchoolTerm("2026", "3"),
                SchoolTerm("2025", "12"),
                SchoolTerm("2025", "3"),
                SchoolTerm("2024", "12"),
                SchoolTerm("2024", "3"),
            ),
            terms,
        )
    }

    @Test fun sameAsNormalizesSemesterCode() {
        assertTrue(SchoolTerm("2025", "3").sameAs(SchoolTerm("2025", "01")))
        assertTrue(SchoolTerm("2025", "12").sameAs(SchoolTerm("2025", "2")))
        assertFalse(SchoolTerm("2025", "3").sameAs(SchoolTerm("2025", "12")))
    }

    @Test fun examsSortChronologicallyAndPickNearestUpcoming() {
        val raw = listOf(
            Exam("无线网络与移动计算", "2027-01-05(09:00-11:00)", "BX-413", "7"),
            Exam("数字通信原理及协议", "2027-01-04(14:30-16:30)", "BW-211", "37"),
            Exam("计算机组成原理", "2027-01-04(09:00-11:00)", "BW-309", "18"),
        )
        val beforeAll = java.time.LocalDateTime.of(2026, 12, 9, 12, 0)
        val sortedBefore = sortExams(raw, beforeAll)
        assertEquals(
            listOf("计算机组成原理", "数字通信原理及协议", "无线网络与移动计算"),
            sortedBefore.map { it.name },
        )
        assertEquals("计算机组成原理", nearestUpcomingExam(raw, beforeAll)?.name)

        val afterFirst = java.time.LocalDateTime.of(2027, 1, 4, 12, 0)
        val sortedMid = sortExams(raw, afterFirst)
        assertEquals(
            listOf("数字通信原理及协议", "无线网络与移动计算", "计算机组成原理"),
            sortedMid.map { it.name },
        )
        assertEquals("数字通信原理及协议", nearestUpcomingExam(raw, afterFirst)?.name)

        val afterAll = java.time.LocalDateTime.of(2027, 1, 6, 0, 0)
        assertEquals(null, nearestUpcomingExam(raw, afterAll))
    }
}
