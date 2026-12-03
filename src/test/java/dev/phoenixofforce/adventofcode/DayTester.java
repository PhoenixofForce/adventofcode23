package dev.phoenixofforce.adventofcode;

import dev.phoenixofforce.adventofcode.meta.FileUtils;
import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import org.junit.jupiter.api.DynamicTest;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DayTester {

    public static Stream<DynamicTest> testDay(Puzzle solver, int year, int day, int part) throws IOException {
        File testCaseFolder = null;
        try {
            testCaseFolder = ResourceUtils.getFile("classpath:" + FileUtils.getFileName(day, year));
        } catch (FileNotFoundException _) { }
        if(testCaseFolder == null || !testCaseFolder.isDirectory()) return Stream.of();

       return Files.list(testCaseFolder.toPath())
               .filter(f -> f.getFileName().toString().startsWith("part" + part + "_"))
               .sorted(Comparator.comparing(Path::toString))
               .map(testCase -> DynamicTest.dynamicTest(testCase.getFileName().toString(), () -> {
                   List<String> lines = Files.readAllLines(testCase);
                   if(lines.isEmpty()) return;

                   String expected = lines.getFirst();
                   PuzzleInput input = new PuzzleInput(lines.stream().skip(1).toList());
                   String result;
                   if(part == 1 )result = solver.solvePart1(input).toString();
                   else result = solver.solvePart2(input).toString();
                   assertEquals(expected, result);
               }));
    }

}
