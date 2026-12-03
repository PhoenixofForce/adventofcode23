package dev.phoenixofforce.adventofcode.{{package}};

import dev.phoenixofforce.adventofcode.DayTester;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.util.stream.Stream;

public class Day{{day}}Test {

    private final Day{{day}} solver = new Day{{day}}();

    @TestFactory
    Stream<DynamicTest> testPart1() throws IOException {
        return DayTester.testDay(solver, {{year}}, {{day_simple}}, 1);
    }

    @TestFactory
    Stream<DynamicTest> testPart2() throws IOException {
        return DayTester.testDay(solver, {{year}}, {{day_simple}}, 2);
    }
}
