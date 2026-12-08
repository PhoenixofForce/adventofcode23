package dev.phoenixofforce.adventofcode.y2026.day08;

import dev.phoenixofforce.adventofcode.AdventofcodeApplication;
import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

@Slf4j
@Component
public class Day08_2026 implements Puzzle {

    static void main() {
        AdventofcodeApplication.run(8, 2026);
    }

    @Override
    public Object solvePart1(PuzzleInput input) {
        String seed = input.getLines().getFirst().split(" ")[1];
        long passwordStart = Long.parseLong(input.getLines().get(1).split(" ")[2]);
        long passwordLength = Long.parseLong(input.getLines().get(2).split(" ")[2]);

        return solve(seed, passwordStart, passwordLength);
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        String seed = input.getLines().getFirst().split(" ")[1];
        long passwordStart = Long.parseLong(input.getLines().get(1).split(" ")[2]) + 100000000000000L;
        long passwordLength = Long.parseLong(input.getLines().get(2).split(" ")[2]);

        return solve(seed, passwordStart, passwordLength);
    }

    private String solve(String seed, long passwordStart, long passwordLength) {
        String password = "";
        for (long i = passwordStart - 1; i < passwordStart + passwordLength - 1; i++) {
            long position = i;
            while (position >= seed.length()) {
                // Everything after {{seed.length()}} follows the triangle number pattern
                /*
                    abcde+
                    row | pass[pos] |   pos   | additionalLength
                    0   | a         |    0    |                0
                    1   | c b       |   2 1   |              1 2
                    2   | e d c     |  4 3 2  |            3 4 5
                
                    index     0 1 2 3 4 | 5 | 6 7 | 8 9 10
                    password  a b c d e | a | c b | e d c
                    additionalLength    | 0 | 1 2 | 3 4 5
                    row                 | 0 |  1  |   2
                    previousRowsLengths | 0 |  1  |   3
                    indexInRow          | 0 | 0 1 | 0 1 2
                    position            | 0 | 2 1 | 4 3 2
                 */
                long additionalLength = position - seed.length();

                long row = (long) Math.floor((Math.sqrt(1 + 8 * additionalLength) - 1) / 2); // technically the number of already completed rows
                long previousRowsLengths = (row * (row + 1)) / 2;
                long indexInRow = additionalLength - previousRowsLengths;
                position = 2 * row - indexInRow; // reversing the order, since each row copies password[row]...password[2*row]
            }
            password += seed.charAt((int) position);
        }
        return password;
    }

}
