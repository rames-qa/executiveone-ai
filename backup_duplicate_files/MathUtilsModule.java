package com.executiveone.ai.module;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MathUtilsModule implements CommandModule {

    private static final Pattern RANGE_PATTERN =
            Pattern.compile("pick a number between (-?\\d+) and (-?\\d+)");

    private static final Pattern PRIME_PATTERN =
            Pattern.compile("is (-?\\d+) prime");

    private static final Pattern DIV_PATTERN =
            Pattern.compile("is (-?\\d+) divisible by (-?\\d+)");

    private static final Pattern PF_PATTERN =
            Pattern.compile("prime factorization of (\\d+)");

    private static final Pattern SQRT_PATTERN =
            Pattern.compile("square root of (\\d+(?:\\.\\d+)?)");

    // Check whether a number is prime
    public static boolean isPrime(int n) {

        if (n < 2) {
            return false;
        }

        if (n == 2 || n == 3) {
            return true;
        }

        if (n % 2 == 0 || n % 3 == 0) {
            return false;
        }

        for (int i = 5; (long) i * i <= n; i += 6) {

            if (n % i == 0 || n % (i + 2) == 0) {
                return false;
            }
        }

        return true;
    }

    // Calculate prime factors
    public static List<Integer> primeFactors(int n) {

        List<Integer> factors = new ArrayList<>();

        if (n < 2) {
            return factors;
        }

        int temp = n;

        for (int d = 2; (long) d * d <= temp; d++) {

            while (temp % d == 0) {
                factors.add(d);
                temp /= d;
            }
        }

        if (temp > 1) {
            factors.add(temp);
        }

        return factors;
    }

    // Command category
    @Override
    public CommandCategory category() {

        return CommandCategory.MATH;
    }

    // Handle mathematical commands
    @Override
    public Optional<String> handleCommand(String command) {

        if (command == null || command.trim().isEmpty()) {
            return Optional.empty();
        }

        String cmd = command.trim().toLowerCase();

        ThreadLocalRandom rng = ThreadLocalRandom.current();

        try {

            // Coin flip
            if (cmd.equals("heads or tails")
                    || cmd.equals("flip a coin")) {

                return Optional.of(
                        "ExecutiveOne AI: "
                        + (rng.nextBoolean() ? "Heads" : "Tails")
                );
            }

            // Random number
            if (cmd.equals("pick a random number")) {

                return Optional.of(
                        "ExecutiveOne AI: " + rng.nextInt(0, 101)
                );
            }

            // Random number within range
            Matcher rangeMatcher = RANGE_PATTERN.matcher(cmd);

            if (rangeMatcher.matches()) {

                int low = Integer.parseInt(rangeMatcher.group(1));
                int high = Integer.parseInt(rangeMatcher.group(2));

                if (low > high) {
                    int temp = low;
                    low = high;
                    high = temp;
                }

                long result = rng.nextLong(
                        (long) low, (long) high + 1
                );

                return Optional.of(
                        "ExecutiveOne AI: " + result
                );
            }

            // Roll two dice
            if (cmd.equals("roll the dice")) {

                return Optional.of(
                        "ExecutiveOne AI: Rolled "
                        + rng.nextInt(1, 7) + " and "
                        + rng.nextInt(1, 7)
                );
            }

            // Roll one die
            if (cmd.equals("roll a die")) {

                return Optional.of(
                        "ExecutiveOne AI: Rolled "
                        + rng.nextInt(1, 7)
                );
            }

            // Prime number
            Matcher primeMatcher = PRIME_PATTERN.matcher(cmd);

            if (primeMatcher.matches()) {

                int num = Integer.parseInt(primeMatcher.group(1));

                return Optional.of(
                        "ExecutiveOne AI: " + num + " is "
                        + (isPrime(num) ? "prime." : "not prime.")
                );
            }

            // Divisibility
            Matcher divMatcher = DIV_PATTERN.matcher(cmd);

            if (divMatcher.matches()) {

                int a = Integer.parseInt(divMatcher.group(1));
                int b = Integer.parseInt(divMatcher.group(2));

                if (b == 0) {
                    return Optional.of(
                            "ExecutiveOne AI: Cannot divide by zero."
                    );
                }

                return Optional.of(
                        "ExecutiveOne AI: " + a + " is "
                        + (a % b == 0 ? "divisible" : "not divisible")
                        + " by " + b + "."
                );
            }

            // Prime factorization
            Matcher pfMatcher = PF_PATTERN.matcher(cmd);

            if (pfMatcher.matches()) {

                int num = Integer.parseInt(pfMatcher.group(1));

                if (num < 2) {
                    return Optional.of(
                            "ExecutiveOne AI: Prime factorization "
                            + "is defined for integers greater than 1."
                    );
                }

                return Optional.of(
                        "ExecutiveOne AI: Prime factors of "
                        + num + " -> " + primeFactors(num)
                );
            }

            // Square root
            Matcher sqrtMatcher = SQRT_PATTERN.matcher(cmd);

            if (sqrtMatcher.matches()) {

                double val = Double.parseDouble(
                        sqrtMatcher.group(1)
                );

                return Optional.of(
                        "ExecutiveOne AI: sqrt("
                        + val + ") = " + Math.sqrt(val)
                );
            }

        } catch (NumberFormatException e) {

            return Optional.of(
                    "ExecutiveOne AI: Please provide a valid number."
            );
        }

        return Optional.empty();
    }
}
