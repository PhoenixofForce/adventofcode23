package dev.phoenixofforce.adventofcode.y2024.day20;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Dijkstra;
import dev.phoenixofforce.adventofcode.solver.Direction;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import lombok.AllArgsConstructor;
import lombok.Data;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class Day20_2024 implements Puzzle {

    @Data
    @AllArgsConstructor
    private static class Cheat {

        private Vec3L start;

        private Vec3L end;

        private long saved;
    }

    @Override
    public Object solvePart1(PuzzleInput input) {
        return getCheatsSavingMoreThan100Seconds(input, 2);
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        return getCheatsSavingMoreThan100Seconds(input, 20);
    }

    private long getCheatsSavingMoreThan100Seconds(PuzzleInput input, long cheatSeconds) {
        Vec3L start = null;
        Vec3L end = null;
        Map<Vec3L, Boolean> isWall = new HashMap<>();

        for (int x = 0; x < input.width(); x++) {
            for (int y = 0; y < input.height(); y++) {
                Vec3L position = new Vec3L(x, y);
                char c = input.getChar(x, y);

                if (c == 'S') start = position;
                else if (c == 'E') end = position;

                isWall.put(position, c == '#');
            }
        }

        Dijkstra.End<Vec3L> path = Dijkstra.from(start)
            .to(end)
            .generateNextSteps(state -> getNextSteps(isWall, state))
            .getFirst();

        long normalSeconds = path.getDistance();

        Map<Vec3L, Long> normalDistances = new HashMap<>();
        for (int i = 0; i < path.getPath().size(); i++) {
            Vec3L element = path.getPath().get(i);
            long distance = normalSeconds - i;
            normalDistances.put(element, distance);
        }

        Set<Cheat> cheats = new HashSet<>();
        for (Vec3L position : path.getPath()) {
            List<Cheat> cheatSkips = new ArrayList<>();
            for (long dx = -cheatSeconds; dx <= cheatSeconds; dx++) {
                for (long dy = -cheatSeconds; dy <= cheatSeconds; dy++) {
                    long steps = Math.abs(dx) + Math.abs(dy);
                    if (steps > cheatSeconds) continue;
                    cheatSkips.add(new Cheat(null, new Vec3L(position.x + dx, position.y + dy), steps));
                }
            }

            long normalDistance = normalDistances.get(position);
            for (Cheat cheat : cheatSkips) {
                if (isWall.getOrDefault(cheat.getEnd(), true)) continue;
                long distanceAfterCheat = normalDistances.get(cheat.getEnd());
                long savedDistance = normalDistance - distanceAfterCheat - cheat.getSaved();
                if (savedDistance >= 100) {
                    cheats.add(new Cheat(position, cheat.getEnd(), savedDistance));
                }
            }
        }

        return cheats.size();
    }

    private List<Vec3L> getNextSteps(Map<Vec3L, Boolean> isWall, Vec3L currentState) {
        List<Vec3L> out = new ArrayList<>();

        for (Vec3L p : Direction
            .getNeighbors4(currentState)) {
            if (!isWall.getOrDefault(p, true)) {
                out.add(p);
            }
        }

        return out;
    }
}
