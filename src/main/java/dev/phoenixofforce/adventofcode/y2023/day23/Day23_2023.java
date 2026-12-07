package dev.phoenixofforce.adventofcode.y2023.day23;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Direction;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class Day23_2023 implements Puzzle {

    @Data
    @AllArgsConstructor
    @EqualsAndHashCode
    private static class State {

        private State previous;

        private Vec3L pos;

        private int length;

        boolean contains(Vec3L p) {
            if (pos.equals(p)) return true;
            if (previous == null) return false;
            return previous.contains(p);
        }
    }

    @Data
    @AllArgsConstructor
    @EqualsAndHashCode
    static class Edge {

        Vec3L first, second;

        int length;
    }

    @Override
    public Object solvePart1(PuzzleInput input) {
        State start = new State(null, new Vec3L(1, 0), 0);
        Stack<State> stack = new Stack<>();
        stack.add(start);

        long most = -1;
        while (!stack.isEmpty()) {
            State current = stack.pop();
            if (current.getPos().y == input.height() - 1) {
                most = Math.max(most, current.length);
                System.out.println(most);
                continue;
            }
            for (State s : advance(input, current)) {
                stack.push(s);
            }
        }

        return most;
    }

    @Override
    public Object solvePart2(PuzzleInput input) {

        Set<Vec3L> uniquePoints = new HashSet<>();
        List<Edge> graph = new ArrayList<>();
        for (int x = 0; x < input.width(); x++) {
            for (int y = 0; y < input.height(); y++) {
                if (input.getChar(x, y) != '#') {
                    List<State> neighbors = advance(input, new State(null, new Vec3L(x, y), 0));
                    for (State s : neighbors) {
                        if (!(graph.contains(new Edge(new Vec3L(x, y), s.getPos(), 1)) ||
                            graph.contains(new Edge(s.getPos(), new Vec3L(x, y), 1)))) {
                            graph.add(new Edge(new Vec3L(x, y), s.getPos(), 1));
                        }
                        uniquePoints.add(new Vec3L(x, y));
                    }
                }
            }
        }

        System.out.println("graph size");
        System.out.print(graph.size() + " => ");
        boolean change = true;
        while (change) {
            change = false;

            for (Vec3L uniquePoint : uniquePoints) {
                List<Edge> neighbors = graph.stream()
                    .filter(e -> e.first.equals(uniquePoint) || e.second.equals(uniquePoint))
                    .toList();

                if (neighbors.size() == 2) {
                    change = true;
                    Edge e1 = neighbors.get(0);
                    Edge e2 = neighbors.get(1);

                    Vec3L p1 = e1.first.equals(uniquePoint) ? e1.second : e1.first;
                    Vec3L p2 = e2.first.equals(uniquePoint) ? e2.second : e2.first;

                    graph.add(new Edge(p1, p2, e1.length + e2.length));
                    graph.remove(e1);
                    graph.remove(e2);
                    uniquePoints.remove(uniquePoint);
                    break;
                }
            }
        }

        System.out.println(graph.size());

        State start = new State(null, new Vec3L(1, 0), 0);
        Stack<State> stack = new Stack<>();
        stack.add(start);

        long most = -1;
        while (!stack.isEmpty()) {
            State current = stack.pop();
            if (current.getPos().y == input.height() - 1) {
                most = Math.max(most, current.length);
                System.out.println(most);
                continue;
            }
            for (State s : advance(graph, current)) {
                stack.push(s);
            }
        }

        return most;
    }

    private List<State> advance(PuzzleInput input, State in) {

        List<Direction> directions = List.of(Direction.values());
        char current = input.getChar(in.getPos().x, in.getPos().y);
        if (current != '.') {
            directions = List.of(Direction.getDirection4(current));
        }

        List<State> out = new ArrayList<>();
        for (Direction d : directions) {
            Vec3L newPos = in.getPos().add(d);
            if (input.inbounds(newPos.x, newPos.y) &&
                input.getChar(newPos.x, newPos.y) != '#' &&
                !in.contains(newPos)) {
                out.add(new State(in, newPos, in.length + 1));
            }
        }

        return out;
    }

    private List<State> advance(List<Edge> graph, State in) {

        List<Edge> outgoingEdges = graph.stream()
            .filter(e -> e.first.equals(in.getPos()) || e.second.equals(in.getPos()))
            .toList();

        List<State> out = new ArrayList<>();
        for (Edge e : outgoingEdges) {
            Vec3L other = e.first.equals(in.getPos()) ? e.second : e.first;
            if (!in.contains(other)) out.add(new State(in, other, in.length + e.length));
        }

        return out;
    }
}
