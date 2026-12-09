package org.minisurveymonkey;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

// Unit tests for Question.validate() - plain objects, no Spring context.
class QuestionValidationTests {

    // A complete NUMBER question (min 1, max 10) is valid
    @Test
    void validNumberQuestionPasses() {
        Question q = TestHelpers.createTestQuestion("How old are you?", QuestionType.NUMBER);
        assertNull(q.validate());
    }

    // A NUMBER question whose min is not below its max is rejected
    @Test
    void numberQuestionWithMinNotBelowMaxFails() {
        Question q = TestHelpers.createTestQuestion("Pick a number", QuestionType.NUMBER);
        q.setMinValue(10);
        q.setMaxValue(10);
        assertEquals("Max value must be larger than minimum value", q.validate());
    }

    // A NUMBER question missing one of its bounds is rejected
    @Test
    void numberQuestionNeedsBothBounds() {
        Question q = TestHelpers.createTestQuestion("Pick a number", QuestionType.NUMBER);
        q.setMaxValue(null);
        assertEquals("Questions must have both a maximum and minimum number", q.validate());
    }

    // A CHOICE question with only one option is rejected
    @Test
    void choiceQuestionNeedsTwoOptions() {
        Question q = TestHelpers.createTestQuestion("Do you agree?", QuestionType.CHOICE);
        q.getOptions().remove("No");
        assertEquals("Choice style questions must have at least 2 options", q.validate());
    }

    // A question with blank text is rejected
    @Test
    void blankTextFails() {
        Question q = TestHelpers.createTestQuestion("   ", QuestionType.TEXT);
        assertEquals("Cannot have blank question", q.validate());
    }

    // A question with no type is rejected before anything else is checked
    @Test
    void missingTypeFails() {
        Question q = new Question();
        q.setText("No type yet");
        assertEquals("Please choose a question type", q.validate());
    }
}
