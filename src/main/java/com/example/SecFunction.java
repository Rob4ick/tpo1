package com.example;

public class SecFunction {
    private static final double DEFAULT_EPSILON = 1e-12;
    private static final int DEFAULT_MAX_ITERATIONS = 100;
    private static final double POLE_EPSILON = 1e-14;

    public static double sec(double x) {
        return sec(x, DEFAULT_EPSILON, DEFAULT_MAX_ITERATIONS);
    }

    public static double sec(double x, double eps, int maxIterations) {
        if (Double.isNaN(x) || Double.isInfinite(x)) {
            throw new IllegalArgumentException("x должен быть конечным числом");
        }
        if (eps <= 0 || Double.isNaN(eps) || Double.isInfinite(eps)) {
            throw new IllegalArgumentException("Точность должна быть положительным числом");
        }
        if (maxIterations <= 0) {
            throw new IllegalArgumentException("Количество итераций должно быть больше нуля");
        }

        double xr = x % (2.0 * Math.PI);

        double cos = cosMaclaurin(xr, eps * 0.1, maxIterations);
        if (Math.abs(cos) < POLE_EPSILON) {
            throw new ArithmeticException("sec(x) не определен для x = pi/2 + k*pi");
        }

        return 1.0 / cos;
    }

    private static double cosMaclaurin(double x, double epsilon, int maxIterations) {
        double sum = 1.0;
        double term = 1.0;
        double x2 = x * x;

        for (int n = 1; n <= maxIterations; n++) {
            term *= -x2 / ((2.0 * n - 1.0) * (2.0 * n));
            sum += term;
            if (Math.abs(term) < epsilon) {
                break;
            }
        }

        return sum;
    }
}