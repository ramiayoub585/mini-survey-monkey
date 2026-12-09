package org.minisurveymonkey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ApiVersioningDemoTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SurveyRepository surveyRepository;

    @Autowired
    private SurveyResponseRepository responseRepository;

    private String url;

    // Set up a closed survey with one CHOICE question and 3 responses
    @BeforeEach
    void setUp() {
        Survey survey = TestHelpers.createTestSurvey(surveyRepository, "Versioning Test");
        Question question = new Question();
        question.setQuestionType(QuestionType.CHOICE);
        question.setText("When do you usually drink it?");
        question.getOptions().addAll(List.of("Morning", "Afternoon", "Evening"));
        survey.addQuestion(question);
        survey.setActive(false);
        survey = surveyRepository.saveAndFlush(survey);

        Question saved = survey.getQuestions().get(0);
        for (String choice : List.of("Morning", "Morning", "Afternoon")) {
            Answer answer = new Answer();
            answer.setQuestion(saved);
            answer.setAnswer(choice);
            SurveyResponse response = new SurveyResponse();
            response.setSurvey(survey);
            response.addAnswer(answer);
            responseRepository.save(response);
        }

        url = "/api/surveys/" + survey.getId() + "/results";
    }

    // Test that version 1.0 has question and counts but no type or total
    @Test
    void version1HasQuestionAndCounts() throws Exception {
        mockMvc.perform(get(url).header("X-API-Version", "1.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].question").value("When do you usually drink it?"))
                .andExpect(jsonPath("$[0].counts.Morning").value(2))
                .andExpect(jsonPath("$[0].counts.Afternoon").value(1))
                .andExpect(jsonPath("$[0].type").doesNotExist())
                .andExpect(jsonPath("$[0].total").doesNotExist());
    }

    // Test that version 2.0 adds the question type and the total
    @Test
    void version2HasTypeAndTotal() throws Exception {
        mockMvc.perform(get(url).header("X-API-Version", "2.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("CHOICE"))
                .andExpect(jsonPath("$[0].total").value(3))
                .andExpect(jsonPath("$[0].counts.Morning").value(2));
    }

    // Test that no header falls back to the default 1.0 shape
    @Test
    void noHeaderGivesVersion1() throws Exception {
        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].question").exists())
                .andExpect(jsonPath("$[0].type").doesNotExist());
    }

    // Test that 2.1 is served by the 2.0+ method
    @Test
    void version21UsesVersion2Method() throws Exception {
        mockMvc.perform(get(url).header("X-API-Version", "2.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("CHOICE"))
                .andExpect(jsonPath("$[0].total").value(3));
    }

    // Test that unsupported versions return 400
    @Test
    void unsupportedVersionsReturn400() throws Exception {
        mockMvc.perform(get(url).header("X-API-Version", "1.5")).andExpect(status().isBadRequest());
        mockMvc.perform(get(url).header("X-API-Version", "3.0")).andExpect(status().isBadRequest());
    }

    // Test that the HTML pages still load without a header
    @Test
    void htmlPagesLoadWithoutHeader() throws Exception {
        mockMvc.perform(get("/surveyor").sessionAttr(LoginController.SESSION_KEY, true)).andExpect(status().isOk());
        mockMvc.perform(get("/respondent")).andExpect(status().isOk());
    }

    // Test that an open survey returns 403
    @Test
    void openSurveyReturns403() throws Exception {
        Survey open = TestHelpers.createTestSurvey(surveyRepository, "Open Versioning Test");

        mockMvc.perform(get("/api/surveys/" + open.getId() + "/results").header("X-API-Version", "1.0"))
                .andExpect(status().isForbidden());
    }
}
