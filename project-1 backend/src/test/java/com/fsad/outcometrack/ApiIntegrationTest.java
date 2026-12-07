package com.fsad.outcometrack;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Boots the whole app against H2 with the demo seed data and exercises the main flows and access rules. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void requestWithoutTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/courses"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void badLoginIsUnauthorized() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"teacher@outcometrack.dev\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void validationErrorsListFields() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"\",\"email\":\"not-an-email\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void teacherSeesCourseAttainment() throws Exception {
        String token = login("teacher@outcometrack.dev", "Teacher@123");
        long courseId = firstCourseId(token);

        mvc.perform(auth(get("/api/courses/" + courseId + "/attainment"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolledStudents").value(6))
                .andExpect(jsonPath("$.outcomes", hasSize(4)))
                .andExpect(jsonPath("$.outcomes[0].assessedStudents").value(6))
                .andExpect(jsonPath("$.overallAttainmentPercent").isNumber());

        mvc.perform(auth(get("/api/courses/" + courseId + "/attainment/matrix"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows", hasSize(6)));

        mvc.perform(auth(get("/api/courses/" + courseId + "/gradebook"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assessments", hasSize(5)));

        mvc.perform(auth(get("/api/teacher/dashboard"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCourses").value(2))
                .andExpect(jsonPath("$.totalStudents").value(6));

        mvc.perform(auth(get("/api/reports/courses/" + courseId + "/outcomes.csv"), token))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("outcome-report.csv")));
    }

    @Test
    void studentSeesOwnProgressButNotTeacherViews() throws Exception {
        // student6 is the weakest demo student, so they have weak areas with recommendations
        String token = login("student6@outcometrack.dev", "Student@123");

        String dashboard = mvc.perform(auth(get("/api/me/dashboard"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolledCourses").value(2))
                .andReturn().getResponse().getContentAsString();
        long courseId = json.readTree(dashboard).get("courses").get(0).get("courseId").asLong();

        mvc.perform(auth(get("/api/me/courses/" + courseId + "/progress"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outcomes", hasSize(4)))
                .andExpect(jsonPath("$.weakAreas", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.weakAreas[0].recommendations", hasSize(greaterThan(0))));

        mvc.perform(auth(get("/api/courses/" + courseId + "/attainment"), token))
                .andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/courses/" + courseId + "/gradebook"), token))
                .andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/users"), token))
                .andExpect(status().isForbidden());
    }

    @Test
    void teacherCannotOpenAnotherTeachersCourse() throws Exception {
        String admin = login("admin@test.dev", "Admin@123");
        mvc.perform(auth(post("/api/users"), admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Other Teacher\",\"email\":\"other.teacher@test.dev\",\"password\":\"Other@1234\",\"role\":\"TEACHER\"}"))
                .andExpect(status().isCreated());
        String other = login("other.teacher@test.dev", "Other@1234");
        long courseId = firstCourseId(login("teacher@outcometrack.dev", "Teacher@123"));

        mvc.perform(auth(get("/api/courses/" + courseId), other)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/courses/" + courseId + "/attainment"), other)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/courses"), other)).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void scoresAboveMaxMarksAreRejected() throws Exception {
        String token = login("teacher@outcometrack.dev", "Teacher@123");
        long courseId = firstCourseId(token);
        JsonNode assessments = json.readTree(mvc.perform(auth(get("/api/courses/" + courseId + "/assessments"), token))
                .andReturn().getResponse().getContentAsString());
        long assessmentId = assessments.get(0).get("id").asLong();
        JsonNode roster = json.readTree(mvc.perform(auth(get("/api/courses/" + courseId + "/students"), token))
                .andReturn().getResponse().getContentAsString());
        long studentId = roster.get(0).get("studentId").asLong();

        mvc.perform(auth(put("/api/assessments/" + assessmentId + "/scores"), token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scores\":[{\"studentId\":" + studentId + ",\"marksObtained\":9999}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("exceed")));
    }

    private String login(String email, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new Login(email, password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = json.readTree(body).get("token").asText();
        assertThat(token).isNotBlank();
        return token;
    }

    private long firstCourseId(String token) throws Exception {
        String body = mvc.perform(auth(get("/api/courses"), token)).andReturn().getResponse().getContentAsString();
        return json.readTree(body).get(0).get("id").asLong();
    }

    private static MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder builder, String token) {
        return builder.header("Authorization", "Bearer " + token);
    }

    private record Login(String email, String password) {
    }
}
