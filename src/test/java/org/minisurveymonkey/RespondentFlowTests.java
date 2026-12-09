package org.minisurveymonkey;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

// Integration tests for the respondent side: list -> fill -> confirmation.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RespondentFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SurveyRepository surveyRepository;

    @Autowired
    private SurveyResponseRepository responseRepository;

    // The respondent list shows open surveys and hides closed ones
    @Test
    void respondentListHidesClosedSurveys() throws Exception {
        TestHelpers.createTestSurvey(surveyRepository, "Open One");
        Survey closed = TestHelpers.createTestSurvey(surveyRepository, "Closed One");
        closed.setActive(false);
        surveyRepository.save(closed);

        mockMvc.perform(get("/respondent"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Open One")))
                .andExpect(content().string(not(containsString("Closed One"))));
    }

    // M2 feedback: the confirmation page shows the survey title and uses the shared stylesheet and header
    @Test
    void confirmationPageIsStyledAndShowsTitle() throws Exception {
        Survey survey = TestHelpers.createTestSurvey(surveyRepository, "Styled Confirmation");

        mockMvc.perform(get("/surveys/" + survey.getId() + "/confirmation")
                        .flashAttr("submissionSuccess", true))
                .andExpect(status().isOk())
                .andExpect(view().name("confirmation"))
                .andExpect(content().string(containsString("Styled Confirmation")))
                .andExpect(content().string(containsString("/css/style.css")))
                .andExpect(content().string(containsString("Mini-SurveyMonkey")));
    }

    // Opening the confirmation page directly, without submitting, sends you back to the survey list
    @Test
    void confirmationWithoutSubmittingRedirects() throws Exception {
        Survey survey = TestHelpers.createTestSurvey(surveyRepository, "No Submission");

        mockMvc.perform(get("/surveys/" + survey.getId() + "/confirmation"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/respondent"));
    }

    // A NUMBER answer outside min..max keeps you on the fill page with an error, and nothing is saved
    @Test
    void outOfRangeNumberIsRejected() throws Exception {
        Survey survey = TestHelpers.createTestSurvey(surveyRepository, "Range Test");
        survey.addQuestion(TestHelpers.createTestQuestion("Rate us 1 to 10", QuestionType.NUMBER));
        surveyRepository.saveAndFlush(survey);
        long questionId = surveyRepository.findById(survey.getId()).orElseThrow().getQuestions().get(0).getId();

        long before = responseRepository.count();
        mockMvc.perform(post("/surveys/" + survey.getId() + "/fill").param("q_" + questionId, "42"))
                .andExpect(status().isOk())
                .andExpect(view().name("fill"))
                .andExpect(content().string(containsString("Enter a number between 1 and 10.")));
        assertEquals(before, responseRepository.count()); // nothing saved
    }

    // A full happy path: submitting a valid number saves one response and goes to the confirmation page
    @Test
    void validNumberIsSavedAndRedirectsToConfirmation() throws Exception {
        Survey survey = TestHelpers.createTestSurvey(surveyRepository, "Happy Path");
        survey.addQuestion(TestHelpers.createTestQuestion("Rate us 1 to 10", QuestionType.NUMBER));
        surveyRepository.saveAndFlush(survey);
        long questionId = surveyRepository.findById(survey.getId()).orElseThrow().getQuestions().get(0).getId();

        long before = responseRepository.count();
        mockMvc.perform(post("/surveys/" + survey.getId() + "/fill").param("q_" + questionId, "7"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/surveys/" + survey.getId() + "/confirmation"));
        assertEquals(before + 1, responseRepository.count());
    }
}
