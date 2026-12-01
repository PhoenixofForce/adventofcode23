package dev.phoenixofforce.adventofcode.y2026.day01;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;

import java.util.Comparator;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
public class Day01_2026 implements Puzzle {

    @Override
    public Object solvePart1(PuzzleInput input) {
        return solve(input, true);

    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        return solve(input, false);
    }

    public long solve(PuzzleInput input, boolean reverse) {
        Comparator<Map.Entry<String, Long>> comparator = Comparator.comparingLong(Map.Entry<String, Long>::getValue);
        if(reverse) comparator = comparator.reversed();

        return input.getLines()
                .stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet()
                .stream().sorted(comparator)
                .limit(3)
                .map(Map.Entry::getKey)
                .mapToLong(Long::parseLong)
                .reduce(1, (a, b) -> a * b);
    }

}
