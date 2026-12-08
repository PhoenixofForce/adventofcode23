package dev.phoenixofforce.adventofcode.{{package}};

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.AdventofcodeApplication;

@Slf4j
@Component
public class Day{{day}} implements Puzzle {

    static void main() {
        AdventofcodeApplication.run({{day_simple}}, {{year}});
    }

    @Override
    public Object solvePart1(PuzzleInput input) {
        return "";
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        return "";
    }

}
