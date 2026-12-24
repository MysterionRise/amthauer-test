package org.mystic.amthauer;

import org.junit.jupiter.api.Test;
import org.mystic.amthauer.Section.Figure;
import org.mystic.amthauer.Section.TaskBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestContentTest {

    @Test
    void sectionsKeepTheirOrderAndTimeLimits() {
        assertEquals(
                List.of("ЗАДАНИЯ 1-20", "ЗАДАНИЯ 21-40", "ЗАДАНИЯ 41-60", "ЗАДАНИЯ 121-140", "ЗАДАНИЯ 141-160"),
                TestContent.SECTIONS.stream().map(Section::title).toList());
        assertEquals(
                List.of(6.0, 7.0, 8.0, 7.0, 9.0),
                TestContent.SECTIONS.stream().map(section -> section.duration().toMinutes()).toList());
    }

    @Test
    void everyTaskIsNumberedCorrectlyAndHasAnAnswer() {
        List<Integer> tasks = new ArrayList<>();
        for (Section section : TestContent.SECTIONS) {
            for (TaskBlock block : section.blocks()) {
                for (int i = 0; i < block.labels().size(); i++) {
                    int task = block.firstTask() + i;
                    assertTrue(block.labels().get(i).startsWith(String.valueOf(task)), "label of task " + task);
                    assertTrue(TestContent.hasAnswer(task), "answer for task " + task);
                    tasks.add(task);
                }
            }
        }
        assertEquals(
                IntStream.concat(IntStream.rangeClosed(1, 60), IntStream.rangeClosed(121, 160)).boxed().toList(),
                tasks);
    }

    @Test
    void everyPictureIsOnTheClasspath() {
        List<Figure> figures = new ArrayList<>();
        for (Section section : TestContent.SECTIONS) {
            figures.addAll(section.figures());
            if (section.instructions().hasExample()) {
                figures.add(section.instructions().example());
            }
        }
        assertEquals(6, figures.size());
        for (Figure figure : figures) {
            assertNotNull(TestContent.class.getResource(figure.resource()), figure.resource());
        }
    }

    @Test
    void scoresAnswers() {
        assertTrue(TestContent.isCorrect(1, "5"));
        assertFalse(TestContent.isCorrect(1, "4"));
        assertFalse(TestContent.isCorrect(1, ""));
        assertFalse(TestContent.isCorrect(61, "1"), "a task that does not exist");
    }

    @Test
    void twoDigitAnswersCountOnlyInAscendingOrder() {
        assertTrue(TestContent.isCorrect(41, "36"));
        assertFalse(TestContent.isCorrect(41, "63"));
    }
}
