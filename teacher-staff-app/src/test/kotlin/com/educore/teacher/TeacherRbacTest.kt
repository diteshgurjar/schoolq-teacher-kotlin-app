package com.educore.teacher

import com.educore.core.model.PermissionSet
import com.educore.teacher.data.ClassStudentRow
import com.educore.teacher.data.TeacherRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TeacherRbacTest {

    @Test
    fun restrictedTeacherCannotAccessMarksOrCreateExam() {
        val limited = PermissionSet(setOf("students.view", "attendance.mark"), "teacher")
        assertTrue(limited.has("attendance.mark"))
        assertFalse(limited.has("exams.marks"))
        assertFalse(limited.has("exams.create"))
        assertFalse(limited.has("fees.collect"))
    }

    @Test
    fun classStudentStatusToggleUpdatesOnlyTargetStudent() {
        val list = listOf(
            ClassStudentRow(1, "01", "A1", "Aarav", "present", 95.0),
            ClassStudentRow(2, "02", "A2", "Diya", "present", 91.0)
        )
        val updated = list.map { if (it.id == 2) it.copy(status = "absent") else it }
        assertEquals("present", updated[0].status)
        assertEquals("absent", updated[1].status)
    }

    @Test
    fun gradeCalculationMatchesAbsentAndThresholds() {
        assertEquals("AB", TeacherRepository.computeGradeLabel(0.0, 100.0, isAbsent = true))
        assertEquals("A+", TeacherRepository.computeGradeLabel(94.0, 100.0, isAbsent = false))
        assertEquals("A", TeacherRepository.computeGradeLabel(88.0, 100.0, isAbsent = false))
        assertEquals("B+", TeacherRepository.computeGradeLabel(76.0, 100.0, isAbsent = false))
        assertEquals("E", TeacherRepository.computeGradeLabel(24.0, 100.0, isAbsent = false))
    }
}
