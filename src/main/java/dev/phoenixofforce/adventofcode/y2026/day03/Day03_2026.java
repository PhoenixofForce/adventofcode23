package dev.phoenixofforce.adventofcode.y2026.day03;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;

import java.util.HashSet;
import java.util.Set;

@Slf4j
@Component
public class Day03_2026 implements Puzzle {

    @Override
    public Object solvePart1(PuzzleInput input) {
        int squares = 0;

        for(int x = 0; x < input.width(); x++) {
            for(int y = 0; y < input.height(); y++) {
                if(input.getChar(x, y) == '.') continue;
                for(int w = 1; w < Math.min(input.width() - x, input.height() - y); w++ ) {
                    if(input.getChar(x + w, y) == '.') continue;
                    if(input.getChar(x, y + w) == '.') continue;
                    if(input.getChar(x + w, y + w) == '.') continue;
                    squares++;
                }
            }
        }

        return squares;
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        int squares = 0;

        for(int x = 0; x < input.width(); x++) {
            for(int y = 0; y < input.height(); y++) {
                if(input.getChar(x, y) == '.') continue;
                for(int w = 1; w < input.width() - x; w++ ) {
                    for(int h = 0; h < input.height() - y; h++ ) {
                        try {
                            if(input.getChar(x + w, y + h) == '.') continue;
                            if(input.getChar(x + w - h, y + w + h) == '.') continue;
                            if(input.getChar(x - h, y + w) == '.') continue;

                            squares++;

                        } catch (IndexOutOfBoundsException _) {}
                    }
                }
            }
        }

        return squares;
    }

}
