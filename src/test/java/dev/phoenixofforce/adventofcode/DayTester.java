package dev.phoenixofforce.adventofcode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import dev.phoenixofforce.adventofcode.meta.CodeGenerator;
import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;

import org.junit.jupiter.api.DynamicTest;

import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public class DayTester {

    public static Stream<DynamicTest> testDay(Puzzle solver, int year, int day, int part) throws IOException {
        File testCaseFolder = null;
        try {
            testCaseFolder = ResourceUtils.getFile("classpath:" + CodeGenerator.getFolderForDay(day, year));
        } catch (FileNotFoundException _) {
        }
        if (testCaseFolder == null || !testCaseFolder.isDirectory()) return Stream.of();

        List<Path> testCases = List.of();
        try (Stream<Path> files = Files.list(testCaseFolder.toPath())) {
            testCases = files.filter(f -> f.getFileName().toString().startsWith("part" + part + "_"))
                .sorted()
                .toList();
        }

        return testCases.stream()
            .map(
                testCase -> DynamicTest.dynamicTest(
                    testCase.getFileName().toString(),
                    () -> {
                        List<String> lines = Files.readAllLines(testCase);
                        assertFalse(lines.isEmpty() || lines.getFirst().isBlank(), "Empty example");

                        String expected = lines.getFirst();
                        PuzzleInput input = new PuzzleInput(lines.stream().skip(1).toList());
                        String result;
                        if (part == 1) result = solver.solvePart1(input).toString();
                        else result = solver.solvePart2(input).toString();
                        assertEquals(expected, result);
                    }));
    }

}
