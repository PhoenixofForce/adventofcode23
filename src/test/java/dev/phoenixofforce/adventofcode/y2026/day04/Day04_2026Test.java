package dev.phoenixofforce.adventofcode.y2026.day04;

import dev.phoenixofforce.adventofcode.DayTester;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.util.stream.Stream;

public class Day04_2026Test {

    private final Day04_2026 solver = new Day04_2026();

    @TestFactory
    Stream<DynamicTest> testPart1() throws IOException {
        return DayTester.testDay(solver, 2026, 4, 1);
    }

    @TestFactory
    Stream<DynamicTest> testPart2() throws IOException {
        return DayTester.testDay(solver, 2026, 4, 2);
    }
}
