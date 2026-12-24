package org.mystic.amthauer;

import javafx.util.Duration;

import java.util.List;

/** One timed part of the test: an instruction screen followed by a screen with tasks. */
record Section(Instructions instructions, Duration duration, List<Figure> figures, List<TaskBlock> blocks) {

    String title() {
        return "ЗАДАНИЯ %d-%d".formatted(blocks.getFirst().firstTask(), blocks.getLast().lastTask());
    }

    /** What is shown before the section starts. {@code example} and {@code details} are null for text-only sections. */
    record Instructions(String text, Figure example, String details) {

        Instructions(String text) {
            this(text, null, null);
        }

        boolean hasExample() {
            return example != null;
        }
    }

    /** A picture from the classpath, placed at {@code y} and scaled down to at most {@code maxHeight}. */
    record Figure(String resource, double y, double maxHeight) {
    }

    /** Consecutively numbered tasks, one row each. The answer field sits {@code fieldOffset} below its label. */
    record TaskBlock(int firstTask, List<String> labels, double y, double fieldOffset) {

        int lastTask() {
            return firstTask + labels.size() - 1;
        }
    }
}
