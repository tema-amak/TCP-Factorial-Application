package com.experiment4.tcpfactorial;

/**
 * Utility class for validating numbers and calculating factorial values.
 * The experiment requirement uses integers from 1 to 9.
 */
public final class FactorialService {

    private FactorialService() {
        // Utility class: no objects needed.
    }

    public static boolean isValidNumber(int number) {
        return number >= 1 && number <= 9;
    }

    public static int factorial(int number) {
        if (!isValidNumber(number)) {
            throw new IllegalArgumentException("Only integers from 1 to 9 are accepted.");
        }

        int result = 1;
        for (int i = 2; i <= number; i++) {
            result *= i;
        }
        return result;
    }
}
