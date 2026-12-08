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
        int n = 1;
        String password = seed;
        while (password.length() < passwordStart + passwordLength) {
            String extension = password.substring(n - 1, 2 * n - 1);
            password += new StringBuilder(extension).reverse().toString();
            n++;
        }

        return password.substring((int) passwordStart - 1, (int) (passwordStart + passwordLength - 1));
    }

}
