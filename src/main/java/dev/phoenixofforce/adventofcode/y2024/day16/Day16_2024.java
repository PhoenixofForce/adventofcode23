package dev.phoenixofforce.adventofcode.y2024.day16;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Dijkstra;
import dev.phoenixofforce.adventofcode.solver.Direction;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.List;

@Component
public class Day16_2024 implements Puzzle {

    private static long solutionPart1 = -1;

    @Data
    @AllArgsConstructor
    private static class State {

        private Vec3L position;

        private Direction facing;

        @EqualsAndHashCode.Exclude
        private long score;
    }

    @Override
    public Object solvePart1(PuzzleInput input) {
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

        State startState = new State(start, Direction.EAST, 0);
        Vec3L finalEnd = end;

        Dijkstra.End<State> endState = Dijkstra.from(startState)
            .to(possibleEnd -> possibleEnd.getPosition().equals(finalEnd))
            .generateNextSteps(state -> getNextMoves(isWall, state, solutionPart1))
            .withAccumulator((state, score) -> state.getScore())
            .getFirst();

        solutionPart1 = endState.getDistance();
        return solutionPart1;
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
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

        State startState = new State(start, Direction.EAST, 0);
        Vec3L finalEnd = end;

        return Dijkstra.from(startState)
            .to(e -> e.getPosition().equals(finalEnd))
            .generateNextSteps(state -> getNextMoves(isWall, state, solutionPart1))
            .withAccumulator((state, score) -> state.getScore())
            .withDebugPrintEveryIteration(5000)
            .getAll()
            .stream()
            .flatMap(e -> e.getPath().stream())
            .map(State::getPosition)
            .distinct()
            .count();
    }

    private List<State> getNextMoves(Map<Vec3L, Boolean> isWall, State currentState, long part1Solution) {
        if (part1Solution >= 0 && currentState.getScore() > part1Solution) {
            return List.of();
        }

        List<State> nextStates = new ArrayList<>();

        Vec3L nextPosition = currentState.getPosition().add(currentState.getFacing());
        if (!isWall.get(nextPosition)) {
            State nextState = new State(nextPosition, currentState.getFacing(), currentState.getScore() + 1);
            nextStates.add(nextState);
        }

        Vec3L nextClockwisePosition = currentState.getPosition()
            .add(currentState.getFacing().clockwise());
        Vec3L nextCounterclockwisePosition = currentState.getPosition()
            .add(currentState.getFacing().counterclockwise());

        boolean isWallClockwise = isWall.get(nextClockwisePosition);
        boolean isWallCounterclockwise = isWall.get(nextCounterclockwisePosition);

        if (!isWallClockwise || isWallCounterclockwise) {
            State nextState = new State(
                currentState.getPosition(),
                currentState.getFacing().clockwise(),
                currentState.getScore() + 1000);
            nextStates.add(nextState);
        }
        if (!isWallCounterclockwise) {
            State nextState = new State(
                currentState.getPosition(),
                currentState.getFacing().counterclockwise(),
                currentState.getScore() + 1000);
            nextStates.add(nextState);
        }

        return nextStates;
    }
}
