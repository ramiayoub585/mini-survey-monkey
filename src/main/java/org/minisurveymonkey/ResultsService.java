package org.minisurveymonkey;

import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResultsService {

    private final SurveyResponseRepository repository;

    public ResultsService(SurveyResponseRepository repository) {
        this.repository = repository;
    }

    @ConcurrencyLimit(limitString = "${app.results.max-concurrent:2}")
    public List<QuestionResult> compile(Survey survey) {

        List<SurveyResponse> responses =
                repository.findBySurvey(survey);

        Map<Long, List<String>> answersByQuestion = new HashMap<>();

        for (SurveyResponse response : responses) {
            for (Answer answer : response.getAnswers()) {

                answersByQuestion.computeIfAbsent(
                        answer.getQuestion().getId(),
                        k -> new ArrayList<>()
                ).add(answer.getAnswer());
            }
        }

        List<QuestionResult> results = new ArrayList<>();

        for (Question question : survey.getQuestions()) {

            results.add(new QuestionResult(
                    question,
                    answersByQuestion.getOrDefault(
                            question.getId(), List.of())
            ));
        }

        return results;
    }
}

