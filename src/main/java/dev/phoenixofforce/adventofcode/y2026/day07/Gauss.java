package dev.phoenixofforce.adventofcode.y2026.day07;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;

@Slf4j
public class Gauss {

    public static final String RESULT_KEY = "_RESULT";

    public static Map<String, BigDecimal> solve(List<Map<String, BigDecimal>> equations) {
        List<String> vars = equations.stream()
            .flatMap(e -> e.keySet().stream())
            .distinct()
            .filter(e -> !RESULT_KEY.equals(e))
            .toList();

        boolean[] usedEquations = new boolean[equations.size()];
        for (String var : vars) {
            Map<String, BigDecimal> pivotEquation = null;
            for (int i = 0; i < equations.size(); i++) {
                if (usedEquations[i]) continue;
                var equation = equations.get(i);
                if (!equation.containsKey(var)) continue;
                if (equation.get(var).compareTo(BigDecimal.ZERO) == 0) continue;
                usedEquations[i] = true;
                pivotEquation = equation;
                break;
            }

            if (pivotEquation == null) continue;
            normalizeFor(pivotEquation, var);

            for (Map<String, BigDecimal> equation : equations) {
                if (equation == pivotEquation) continue;
                subtract(equation, pivotEquation, equation.get(var));
                normalizeFor(equation, var);
            }
        }

        Map<String, BigDecimal> out = new HashMap<>();
        for (var equation : equations) {
            List<String> varsLeft = equation.keySet().stream().filter(e -> !RESULT_KEY.equals(e))
                .filter(e -> equation.get(e).compareTo(BigDecimal.ZERO) != 0).toList();
            if (varsLeft.size() != 1) {
                log.info("{} is not solved", equation);
                continue;
            }
            log.info("{} = {} ({})", varsLeft.getFirst(), equation.get(RESULT_KEY), equation);
            out.put(varsLeft.getFirst(), equation.get(RESULT_KEY));
        }
        return out;
    }

    private static void subtract(Map<String, BigDecimal> equation1, Map<String, BigDecimal> equation2,
        BigDecimal multiplier) {
        if (multiplier == null || multiplier.compareTo(BigDecimal.ZERO) == 0) return;
        for (String var : equation2.keySet()) {
            equation1.put(
                var,
                equation1.getOrDefault(var, BigDecimal.ZERO).subtract(equation2.get(var).multiply(multiplier)));
        }
        cleanup(equation1);
    }

    private static void normalizeFor(Map<String, BigDecimal> equation, String var) {
        if (!equation.containsKey(var)) return;
        BigDecimal value = equation.get(var);
        if (value.compareTo(BigDecimal.ZERO) == 0) return;
        equation.replaceAll((_, v) -> v.divide(value, MathContext.DECIMAL128));
        cleanup(equation);
    }

    private static void cleanup(Map<String, BigDecimal> equation) {
        Set<String> toRemove = new HashSet<>();
        for (String var : equation.keySet()) {
            if (RESULT_KEY.equals(var)) continue;
            if (equation.get(var).compareTo(BigDecimal.ZERO) == 0) {
                toRemove.add(var);
            }
        }
        toRemove.forEach(equation::remove);
    }

}
