package com.example.cattleinsurance

import com.example.cattleinsurance.model.StaffLoginRequest
import com.example.cattleinsurance.model.StaffLoginResponse
import com.example.cattleinsurance.model.StaffMpcs
import com.example.cattleinsurance.model.StaffRegisterRequest
import com.example.cattleinsurance.model.StaffRegisterResponse
import com.example.cattleinsurance.model.StaffRole
import com.example.cattleinsurance.model.StaffUser
import com.example.cattleinsurance.model.StaffVillage
import com.example.cattleinsurance.utils.RoleConstants
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StaffAuthIntegrationTest {

    private val gson = Gson()

    @Test
    fun testSeniorOfficerRegistrationRequest_omitsMpcsAndVetTypeInJson() {
        val request = StaffRegisterRequest(
            full_name = "Test Senior Officer",
            phone = "9000000105",
            pin = "123456",
            village_id = 2L,
            mpcs_id = null,
            address = "Bangalore Zone Office",
            consent_given = true,
            lang_code = "en",
            veterinarian_type = null
        )

        val json = gson.toJson(request)

        assertTrue(json.contains("\"full_name\":\"Test Senior Officer\""))
        assertTrue(json.contains("\"phone\":\"9000000105\""))
        assertTrue(json.contains("\"village_id\":2"))
        assertFalse(json.contains("mpcs_id"))
        assertFalse(json.contains("veterinarian_type"))
    }

    @Test
    fun testContractVeterinarianRegistrationRequest_includesVetTypeAndMpcs() {
        val request = StaffRegisterRequest(
            full_name = "Test Contract Veterinarian",
            phone = "9000000101",
            pin = "123456",
            village_id = 2L,
            mpcs_id = 4L,
            address = "Bangalore Clinic",
            consent_given = true,
            lang_code = "en",
            veterinarian_type = "contract"
        )

        val json = gson.toJson(request)

        assertTrue(json.contains("\"mpcs_id\":4"))
        assertTrue(json.contains("\"veterinarian_type\":\"contract\""))
    }

    @Test
    fun testPermanentVeterinarianRegistrationRequest_includesPermanentVetType() {
        val request = StaffRegisterRequest(
            full_name = "Test Permanent Veterinarian",
            phone = "9000000102",
            pin = "123456",
            village_id = 2L,
            mpcs_id = 4L,
            address = "Bangalore Clinic",
            consent_given = true,
            lang_code = "en",
            veterinarian_type = "permanent"
        )

        val json = gson.toJson(request)

        assertTrue(json.contains("\"mpcs_id\":4"))
        assertTrue(json.contains("\"veterinarian_type\":\"permanent\""))
    }

    @Test
    fun testExtensionAgentRegistrationRequest_includesMpcsOmitsVetType() {
        val request = StaffRegisterRequest(
            full_name = "Test Extension Agent",
            phone = "9000000103",
            pin = "123456",
            village_id = 2L,
            mpcs_id = 4L,
            address = "Bangalore Center",
            consent_given = true,
            lang_code = "en"
        )

        val json = gson.toJson(request)

        assertTrue(json.contains("\"mpcs_id\":4"))
        assertFalse(json.contains("veterinarian_type"))
    }

    @Test
    fun testCampInchargeRegistrationRequest_includesMpcsOmitsVetType() {
        val request = StaffRegisterRequest(
            full_name = "Test Camp Incharge",
            phone = "9000000104",
            pin = "123456",
            village_id = 2L,
            mpcs_id = 4L,
            address = "Bangalore Camp Office",
            consent_given = true,
            lang_code = "en"
        )

        val json = gson.toJson(request)

        assertTrue(json.contains("\"mpcs_id\":4"))
        assertFalse(json.contains("veterinarian_type"))
    }

    @Test
    fun testStaffLoginRequest_deserialization() {
        val request = StaffLoginRequest(phone = "9000000101", pin = "123456")
        val json = gson.toJson(request)

        assertTrue(json.contains("\"phone\":\"9000000101\""))
        assertTrue(json.contains("\"pin\":\"123456\""))
    }

    @Test
    fun testRoleConstants_roleIdsMapping() {
        assertEquals(3, RoleConstants.ROLE_ID_VETERINARIAN)
        assertEquals(4, RoleConstants.ROLE_ID_EXTENSION_AGENT)
        assertEquals(5, RoleConstants.ROLE_ID_CAMP_INCHARGE)
        assertEquals(6, RoleConstants.ROLE_ID_SENIOR_OFFICER)

        assertEquals(RoleConstants.ROLE_ID_VETERINARIAN, RoleConstants.getExpectedRoleId("VETERINARIAN"))
        assertEquals(RoleConstants.ROLE_ID_EXTENSION_AGENT, RoleConstants.getExpectedRoleId("EXTENSION_AGENT"))
        assertEquals(RoleConstants.ROLE_ID_CAMP_INCHARGE, RoleConstants.getExpectedRoleId("CAMP_INCHARGE"))
        assertEquals(RoleConstants.ROLE_ID_SENIOR_OFFICER, RoleConstants.getExpectedRoleId("SENIOR_OFFICER"))

        assertTrue(RoleConstants.isVeterinarian("VETERINARIAN"))
        assertTrue(RoleConstants.isExtendedAgent("EXTENSION_AGENT"))
        assertTrue(RoleConstants.isCampIncharge("CAMP_INCHARGE"))
        assertTrue(RoleConstants.isSeniorOfficer("SENIOR_OFFICER"))
    }

    @Test
    fun testSeniorOfficerResponse_handlesNullableMpcsSafely() {
        val jsonResponse = """
            {
              "success": true,
              "message": "Registration successful. Pending account approval.",
              "user": {
                "id": "uuid-12345",
                "user_code": "BLC-000-SRO-882311",
                "full_name": "Test Senior Officer",
                "phone": "9000000105",
                "role_id": 6,
                "village_id": 2,
                "mpcs_id": null,
                "address": "Bangalore Zone Office",
                "consent_given": true,
                "lang_code": "en",
                "veterinarian_type": null,
                "profile_picture": null,
                "is_active": false,
                "role": {
                  "id": 6,
                  "code": "SENIOR_OFFICER",
                  "short_code": "SRO",
                  "name": "Senior Officer"
                },
                "village": {
                  "id": 2,
                  "name": "BANGALORECITY"
                },
                "mpcs": null
              }
            }
        """.trimIndent()

        val response = gson.fromJson(jsonResponse, StaffRegisterResponse::class.java)

        assertTrue(response.success == true)
        val user = response.user
        assertEquals("uuid-12345", user?.id)
        assertEquals("BLC-000-SRO-882311", user?.userCode)
        assertEquals("Test Senior Officer", user?.fullName)
        assertEquals(6, user?.roleId)
        assertNull(user?.mpcsId)
        assertNull(user?.mpcs)
        assertNull(user?.veterinarianType)
        assertEquals(false, user?.isActive)
        assertEquals("BANGALORECITY", user?.village?.name)
        assertEquals("Senior Officer", user?.role?.name)
    }

    @Test
    fun testStaffLoginResponse_deserialization() {
        val jsonResponse = """
            {
              "success": true,
              "message": "Login successful",
              "access_token": "mock.jwt.token",
              "token_type": "Bearer",
              "expires_at": 1795856400,
              "expires_in": 86400,
              "user": {
                "id": "user-uuid-001",
                "user_code": "BLC-004-VET-C-7C939C",
                "full_name": "Test Contract Veterinarian",
                "phone": "9000000101",
                "role_id": 3,
                "veterinarian_type": "contract",
                "is_active": true
              }
            }
        """.trimIndent()

        val response = gson.fromJson(jsonResponse, StaffLoginResponse::class.java)

        assertTrue(response.success == true)
        assertEquals("mock.jwt.token", response.accessToken)
        assertEquals("Bearer", response.tokenType)
        assertEquals(1795856400L, response.expiresAt)
        assertEquals("contract", response.user?.veterinarianType)
        assertEquals(true, response.user?.isActive)
        assertEquals(3, response.user?.roleId)
    }
}
