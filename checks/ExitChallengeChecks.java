package dev.sprig.focus;

import java.util.Random;

public class ExitChallengeChecks {
    private static int solve(String prompt) {
        String[] terms = prompt.split(" ");
        if (!prompt.matches("[1-9][0-9]{2} × [1-9][0-9]{2} [−+] [1-9][0-9]{3}"))
            throw new AssertionError(prompt);
        int product = Integer.parseInt(terms[0]) * Integer.parseInt(terms[2]);
        int offset = Integer.parseInt(terms[4]);
        return terms[3].equals("+") ? product + offset : product - offset;
    }

    public static void main(String[] args) {
        Random random = new Random(42);
        for (int i=1; i<=10000; i++) {
            ExitChallenge c = new ExitChallenge(random,i);
            int previous = 0;
            for (int step=0; step<2; step++) {
                String prompt = c.prompt();
                int answer = solve(prompt);
                if (answer<=0 || answer==previous || c.canEnd(i) || c.solved()!=step
                    || c.submit("") || c.submit("text") || c.submit("999999999999999")
                    || c.submit(String.valueOf(previous)) || c.submit(String.valueOf(answer+1))
                    || c.solved()!=step || !c.prompt().equals(prompt) || c.canEnd(i))
                    throw new AssertionError("Invalid attempt advanced progress: "+prompt);
                if (!c.submit(String.valueOf(answer)) || c.solved()!=step+1)
                    throw new AssertionError("Correct answer rejected: "+prompt);
                previous=answer;
            }
            if (!c.canEnd(i) || c.canEnd(i+1) || c.canEnd(0) || c.submit(String.valueOf(previous)))
                throw new AssertionError("Completion or deadline mismatch");
        }
        System.out.println("10,000 two-step challenges passed, including stale answers, retries and deadline changes.");
    }
}
