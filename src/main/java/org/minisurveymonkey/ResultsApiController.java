package org.minisurveymonkey;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * JSON results API. Same URL, two versions, chosen by the X-API-Version header.
 */
@RestController
@RequestMapping("/api/surveys/{id}/results")
public class ResultsApiController {

    public record ResultV1(@Nullable String question, Map<String, Long> counts) {}
    public record ResultV2(@Nullable String question, String type, int total, Map<String, Long> counts) {}

    private final SurveyRepository surveyRepository;
    private final ResultsService resultsService;

    public ResultsApiController(SurveyRepository surveyRepository, ResultsService resultsService) {
        this.surveyRepository = surveyRepository;
        this.resultsService = resultsService;
    }

    @GetMapping(version = "1.0")
    public List<ResultV1> resultsV1(@PathVariable Long id) {
        return compile(id).stream()
                .map(r -> new ResultV1(r.getQuestion().getText(), r.getCounts()))
                .toList();
    }

    @GetMapping(version = "2.0+")
    public List<ResultV2> resultsV2(@PathVariable Long id) {
        return compile(id).stream()
                .map(r -> new ResultV2(
                        r.getQuestion().getText(),
                        String.valueOf(r.getQuestion().getQuestionType()),
                        r.getAnswers().size(),
                        r.getCounts()))
                .toList();
    }

    // Same rules as the HTML results page: 404 if missing, 403 if still open.
    private List<QuestionResult> compile(Long id) {
        Survey survey = surveyRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (survey.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Survey is still open");
        }
        return resultsService.compile(survey);
    }
}