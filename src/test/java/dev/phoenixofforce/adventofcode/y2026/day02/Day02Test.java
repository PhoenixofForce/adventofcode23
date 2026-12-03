package dev.phoenixofforce.adventofcode.y2026.day02;

import dev.phoenixofforce.adventofcode.DayTester;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.util.stream.Stream;

public class Day02Test {

    private final Day02_2026 solver = new Day02_2026();

    @TestFactory
    Stream<DynamicTest> testPart1() throws IOException {
        return DayTester.testDay(solver, 2026, 2, 1);
    }

    @TestFactory
    Stream<DynamicTest> testPart2() throws IOException {
        return DayTester.testDay(solver, 2026, 2, 2);
    }
}
