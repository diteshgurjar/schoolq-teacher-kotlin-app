package com.educore.core

import com.educore.core.model.AdminPolicy
import com.educore.core.model.PermissionSet
import com.educore.core.security.InputValidator
import com.educore.core.security.optBoolSafe
import com.educore.core.security.optDbl
import com.educore.core.security.optIntSafe
import com.educore.core.security.optStr
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionAndValidatorTest {

    @Test
    fun permissionSetRespectsRoleAndKeys() {
        val teacherPerms = PermissionSet(setOf("attendance.mark", "homework.manage"), "teacher")
        assertTrue(teacherPerms.has("attendance.mark"))
        assertFalse(teacherPerms.has("fees.collect"))
        assertTrue(teacherPerms.hasAny("fees.collect", "homework.manage"))

        val superPerms = PermissionSet(emptySet(), "super_admin")
        assertTrue(superPerms.has("anything.at.all"))
    }

    @Test
    fun adminReadOnlyPolicyProtectsAcademics() {
        assertTrue(AdminPolicy.IS_ACADEMIC_READ_ONLY)
        assertEquals("expenses", AdminPolicy.WRITABLE_MODULE)
        assertTrue(AdminPolicy.READ_ONLY_MODULES.contains("students"))
        assertTrue(AdminPolicy.READ_ONLY_MODULES.contains("marks"))
    }

    @Test
    fun inputValidatorNormalizesAndValidatesSafely() {
        assertEquals("https://school.example.com", InputValidator.normalizeBaseUrl("school.example.com/"))
        assertTrue(InputValidator.isSecureHttpsOrLocalDebug("https://erp.school.org"))
        assertFalse(InputValidator.isSecureHttpsOrLocalDebug("http://public-unencrypted.org"))
        assertEquals(1500.5, InputValidator.parsePositiveAmount("1500.5") ?: 0.0, 0.01)
        assertNull(InputValidator.parsePositiveAmount("-50"))
        assertTrue(InputValidator.isIsoDate("2026-12-18"))
        assertFalse(InputValidator.isIsoDate("18/12/2026"))
    }

    @Test
    fun jsonSafeHelpersAvoidNullLiterals() {
        val json = JSONObject().put("name", JSONObject.NULL).put("pct", "92.5").put("flag", 1).put("count", "14")
        assertEquals("fallback", json.optStr("name", "fallback"))
        assertEquals(92.5, json.optDbl("pct"), 0.001)
        assertTrue(json.optBoolSafe("flag"))
        assertEquals(14, json.optIntSafe("count"))
    }
}
