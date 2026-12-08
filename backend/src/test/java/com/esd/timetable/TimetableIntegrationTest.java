package com.esd.timetable;

import com.esd.timetable.entity.AppUser;
import com.esd.timetable.repository.AppUserRepository;
import com.esd.timetable.security.JwtService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TimetableIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private String facultyToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        AppUser facultyUser = appUserRepository.findByEmailIgnoreCaseWithEmployee("faculty.erp@example.com")
                .orElseThrow();
        AppUser adminUser = appUserRepository.findByEmailIgnoreCaseWithEmployee("admin.erp@example.com")
                .orElseThrow();
        facultyToken = jwtService.generateToken(facultyUser);
        adminToken = jwtService.generateToken(adminUser);
    }

    @Test
    void authConfigIsPublic() throws Exception {
        mockMvc.perform(get("/api/auth/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.oauthLoginUrl").value("/oauth2/authorization/google"));
    }

    @Test
    void unauthenticatedRequestsReturn401Never500() throws Exception {
        mockMvc.perform(get("/api/faculty/timetable"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        mockMvc.perform(get("/api/faculty/timetable")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void facultyNormalFlowReturnsTimetableAndEnrolledStudents() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("FACULTY"))
                .andExpect(jsonPath("$.employeeId").value(1));

        mockMvc.perform(get("/api/faculty/timetable")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faculty.fullName").value("Muralidhara V N"))
                .andExpect(jsonPath("$.totalCourses").value(4))
                .andExpect(jsonPath("$.courses[*].courseCode", hasItems("CS511", "CS512", "CS513", "CS514")))
                .andExpect(jsonPath("$.slots[0].room").isNotEmpty())
                .andExpect(jsonPath("$.courses[1].specialisations", hasSize(2)));

        // Filter by day
        mockMvc.perform(get("/api/faculty/timetable")
                        .param("day", "MONDAY")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slots[*].day", everyItem(equalTo("MONDAY"))));

        // Select course 1 (CS511) -> displays enrolled students
        mockMvc.perform(get("/api/faculty/courses/1/students")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course.courseCode").value("CS511"))
                .andExpect(jsonPath("$.enrolledCount").value(5))
                .andExpect(jsonPath("$.students", hasSize(5)))
                .andExpect(jsonPath("$.students[0].rollNumber").value("IMT2022001"));

        // Course 4 (CS514) has 0 enrolled students -> clean 200 OK empty list
        mockMvc.perform(get("/api/faculty/courses/4/students")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolledCount").value(0))
                .andExpect(jsonPath("$.students", hasSize(0)));
    }

    @Test
    void rbacAndOwnershipExceptionsReturn403() throws Exception {
        // Faculty cannot call Admin endpoints
        mockMvc.perform(get("/api/admin/overview")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        // Admin cannot call Faculty-only endpoint
        mockMvc.perform(get("/api/faculty/timetable")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        // Faculty 1 cannot inspect students of Course 5 (taught by Faculty 2)
        mockMvc.perform(get("/api/faculty/courses/5/students")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.code").value("COURSE_ACCESS_DENIED"));
    }

    @Test
    void validationAndNotFoundExceptionsReturn400And404() throws Exception {
        // Invalid day query param
        mockMvc.perform(get("/api/faculty/timetable")
                        .param("day", "FUNDAY")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("INVALID_DAY"));

        // Type mismatch on path variable
        mockMvc.perform(get("/api/faculty/courses/not-a-number/students")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER_TYPE"));

        // Nonexistent course ID
        mockMvc.perform(get("/api/faculty/courses/99999/students")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("COURSE_NOT_FOUND"));
    }

    @Test
    void adminFlowAndConflictDetection() throws Exception {
        // Admin overview & inspect faculty 2 timetable
        mockMvc.perform(get("/api/admin/overview")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalFaculties").value(3))
                .andExpect(jsonPath("$.totalCourses").value(6));

        mockMvc.perform(get("/api/admin/faculties/2/timetable")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courses[0].courseCode").value("CS521"));

        // Room clash conflict -> 409
        String roomClashPayload = """
                {
                  "courseId": 6,
                  "day": "MONDAY",
                  "time": "09:30 - 11:00",
                  "room": "R-101",
                  "building": "Ramanujan Block"
                }
                """;
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roomClashPayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("ROOM_SCHEDULE_CONFLICT"));

        // Faculty clash conflict (CS514 taught by Faculty 1 on MONDAY 09:30 - 11:00 in free room R-299) -> 409
        String facultyClashPayload = """
                {
                  "courseId": 4,
                  "day": "MONDAY",
                  "time": "10:00 - 11:30",
                  "room": "R-299",
                  "building": "Ramanujan Block"
                }
                """;
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(facultyClashPayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("FACULTY_SCHEDULE_CONFLICT"));

        // Invalid time range (start >= end) -> 400
        String badTimePayload = """
                {
                  "courseId": 4,
                  "day": "SATURDAY",
                  "time": "14:00 - 12:00",
                  "room": "R-299",
                  "building": "Ramanujan Block"
                }
                """;
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badTimePayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("INVALID_TIME_RANGE"));

        // Valid schedule creation -> 201 Created, then delete -> 200 OK
        String validSchedulePayload = """
                {
                  "courseId": 4,
                  "day": "SATURDAY",
                  "time": "10:00 - 11:30",
                  "room": "R-299",
                  "building": "Ramanujan Block"
                }
                """;
        MvcResult created = mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validSchedulePayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.day").value("SATURDAY"))
                .andExpect(jsonPath("$.room").value("R-299"))
                .andReturn();

        JsonNode node = objectMapper.readTree(created.getResponse().getContentAsString());
        long scheduleId = node.get("scheduleId").asLong();

        mockMvc.perform(delete("/api/admin/schedules/" + scheduleId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // Duplicate enrollment -> 409
        String duplicateEnroll = """
                {
                  "studentId": 1,
                  "courseId": 1,
                  "comments": "Duplicate check"
                }
                """;
        mockMvc.perform(post("/api/admin/enrollments")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateEnroll))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_ENROLLMENT"));
    }
}
