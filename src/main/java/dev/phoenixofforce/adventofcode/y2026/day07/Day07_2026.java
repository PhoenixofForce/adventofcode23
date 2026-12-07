package dev.phoenixofforce.adventofcode.y2026.day07;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Position;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Component
public class Day07_2026 implements Puzzle {

    @Override
    public Object solvePart1(PuzzleInput input) {
        Map<String, Position> positions = solveWithGauss(input);
        return positions.get("SHOVEL").getX() + "," + positions.get("SHOVEL").getY();
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        Map<String, Position> positions = solveWithGauss(input);
        return positions.get("X").getX() + "," + positions.get("X").getY();
    }

    private Map<String, Position> solveWithGauss(PuzzleInput input) {
        Set<String> vars = new HashSet<>();
        List<Map<String, BigDecimal>> equations = new ArrayList<>();

        for (String line : input.getLines()) {
            Map<String, BigDecimal> equationX = new HashMap<>();
            Map<String, BigDecimal> equationY = new HashMap<>();
            if (line.contains("from")) {
                String[] parts = line.split(" ");
                String firstPoint = parts[0];
                String otherPoint = parts[parts.length - 1];

                String distance = parts[2];
                String[] distancePair = distance.split(",");

                vars.add(firstPoint);
                vars.add(otherPoint);

                //A = B + xy
                //A - B = xy
                equationX.put(firstPoint + "_x", BigDecimal.valueOf(1));
                equationX.put(otherPoint + "_x", BigDecimal.valueOf(-1));
                equationX.put(Gauss.RESULT_KEY, BigDecimal.valueOf(Long.parseLong(distancePair[0])));

                equationY.put(firstPoint + "_y", BigDecimal.valueOf(1));
                equationY.put(otherPoint + "_y", BigDecimal.valueOf(-1));
                equationY.put(Gauss.RESULT_KEY, BigDecimal.valueOf(Long.parseLong(distancePair[1])));
            } else if (line.contains("between")) {
                String[] parts = line.split(" ");
                String point = parts[0];
                String point1 = parts[3];
                String point2 = parts[parts.length - 1];

                vars.add(point);
                vars.add(point1);
                vars.add(point2);

                //A = (B + C) / 2
                //2A - B - C = 0
                equationX.put(point + "_x", BigDecimal.valueOf(2));
                equationX.put(point1 + "_x", BigDecimal.valueOf(-1));
                equationX.put(point2 + "_x", BigDecimal.valueOf(-1));
                equationX.put(Gauss.RESULT_KEY, BigDecimal.ZERO);

                equationY.put(point + "_y", BigDecimal.valueOf(2));
                equationY.put(point1 + "_y", BigDecimal.valueOf(-1));
                equationY.put(point2 + "_y", BigDecimal.valueOf(-1));
                equationY.put(Gauss.RESULT_KEY, BigDecimal.ZERO);
            } else {
                String[] parts = line.split(" ");
                String point = parts[0];

                String coords = parts[parts.length - 1];
                String[] coordPair = coords.split(",");

                vars.add(point);

                //A = xy
                equationX.put(point + "_x", BigDecimal.valueOf(1));
                equationX.put(Gauss.RESULT_KEY, BigDecimal.valueOf(Long.parseLong(coordPair[0])));

                equationY.put(point + "_y", BigDecimal.valueOf(1));
                equationY.put(Gauss.RESULT_KEY, BigDecimal.valueOf(Long.parseLong(coordPair[1])));
            }
            equations.add(equationX);
            equations.add(equationY);
        }

        Map<String, BigDecimal> result = Gauss.solve(equations);
        Map<String, Position> positions = new HashMap<>();
        for (String var : vars) {
            BigDecimal x = result.getOrDefault(var + "_x", BigDecimal.ZERO);
            BigDecimal y = result.getOrDefault(var + "_y", BigDecimal.ZERO);
            positions.put(var, new Position(x.longValue(), y.longValue()));
        }

        return positions;
    }

}
