package org.minisurveymonkey;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "surveyor.password=test")
@AutoConfigureMockMvc
@Transactional
class LoginTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SurveyRepository surveyRepository;

    @Test
    void loggedOutSurveyorRoutesRedirectToLogin() throws Exception {
        Survey survey = TestHelpers.createTestSurvey(surveyRepository, "Login Test");
        String id = String.valueOf(survey.getId());

        String[] urls = {
                "/surveyor",
                "/surveys/" + id,
                "/surveys/" + id + "/questions",
                "/surveys/" + id + "/results"
        };
        for (String url : urls) {
            mockMvc.perform(get(url))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }

        mockMvc.perform(post("/surveys").param("title", "Sneaky Survey"))
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(post("/surveys/" + id + "/close"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void wrongPasswordStaysOnLoginWithError() throws Exception {
        mockMvc.perform(post("/login").param("password", "wrong"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(containsString("Wrong password")));
    }

    @Test
    void correctPasswordReachesSurveyor() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/login").param("password", "test").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/surveyor"));

        mockMvc.perform(get("/surveyor").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("surveyor"));
    }

    @Test
    void respondentRoutesWorkLoggedOut() throws Exception {
        Survey survey = TestHelpers.createTestSurvey(surveyRepository, "Respondent Test");

        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/respondent")).andExpect(status().isOk());
        mockMvc.perform(get("/surveys/" + survey.getId() + "/fill")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
    }
}
