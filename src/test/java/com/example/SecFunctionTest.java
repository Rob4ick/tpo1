package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SecFunctionTest {

    private static Stream<Arguments> tableValues() {
        return Stream.of(
                Arguments.of(0.0, 1.0),
                Arguments.of(Math.PI / 3.0, 2.0),
                Arguments.of(-Math.PI / 3.0, 2.0),
                Arguments.of(Math.PI, -1.0),
                Arguments.of(2.0 * Math.PI, 1.0),
                Arguments.of(Math.PI / 4.0, Math.sqrt(2.0)),
                Arguments.of(2.0 * Math.PI / 3.0, -2.0)
        );
    }

    @MethodSource("tableValues")
    @DisplayName("Проверка табличных значений")
    @ParameterizedTest(name = "sec({0}) ~= {1}")
    void test1(double x, double expected) {
        double actual = SecFunction.sec(x);
        assertEquals(expected, actual, 1e-10);
    }

    private static Stream<Double> values() {
        return Stream.of(
                Math.PI / 2.0,
                -Math.PI / 2.0,
                3.0 * Math.PI / 2.0,
                -3.0 * Math.PI / 2.0
        );
    }

    @MethodSource("values")
    @DisplayName("Проверка не определенных точек")
    @ParameterizedTest(name = "sec({0}) не определен")
    void test2(double x) {
        assertThrows(ArithmeticException.class, () -> SecFunction.sec(x));
    }

    private static Stream<Double> incorrectValues() {
        return Stream.of(
                Double.NaN,
                Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY
        );
    }

    @ParameterizedTest
    @MethodSource("incorrectValues")
    @DisplayName("Некорректные значения x")
    void test3(double x) {
        assertThrows(IllegalArgumentException.class, () -> SecFunction.sec(x));
    }

    @ParameterizedTest
    @MethodSource("incorrectValues")
    @DisplayName("Некорректные значения epsilon")
    void test4(double epsilon) {
        assertThrows(IllegalArgumentException.class, () -> SecFunction.sec(0.0, epsilon, 100));
    }

    private static Stream<Integer> invalidIterations() {
        return Stream.of(0, -1, -100);
    }

    @ParameterizedTest
    @MethodSource("invalidIterations")
    @DisplayName("Некорректные значения maxIterations")
    void test5(int maxIterations) {
        assertThrows(IllegalArgumentException.class, () -> SecFunction.sec(0.0, 1e-8, maxIterations));
    }

    @Test
    @DisplayName("Достижение maxIterations")
    void test7() {
        double actual = SecFunction.sec(Math.PI / 3, 1e-50, 3);
        assertEquals(2.0, actual, 1e-3);
    }
}
