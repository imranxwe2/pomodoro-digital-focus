package dev.sprig.focus;

import java.util.Random;

/** One attempt, scoped to the countdown that was running when confirmed. */
final class ExitChallenge {
    static final int REQUIRED = 2;
    private final long deadline;
    private final Random random;
    private int solved;
    private String prompt;
    private int answer;

    ExitChallenge(Random random, long deadline) {
        this.random = random;
        this.deadline = deadline;
        nextQuestion();
    }

    private void nextQuestion() {
        int previous = answer;
        do {
            int a = factor();
            int b = factor();
            int offset = 1000 + random.nextInt(9000);
            boolean add = random.nextBoolean();
            answer = a * b + (add ? offset : -offset);
            prompt = a + " × " + b + (add ? " + " : " − ") + offset;
        } while (answer == previous);
    }

    private int factor() {
        return (10 + random.nextInt(90)) * 10 + 1 + random.nextInt(9);
    }

    String prompt() { return prompt; }
    int solved() { return solved; }

    boolean submit(String input) {
        if (solved == REQUIRED) return false;
        try {
            if (Integer.parseInt(input.trim()) != answer) return false;
        } catch (NumberFormatException invalid) {
            return false;
        }
        solved++;
        if (solved < REQUIRED) nextQuestion();
        return true;
    }

    boolean canEnd(long currentDeadline) {
        return deadline != 0 && deadline == currentDeadline && solved == REQUIRED;
    }
}
