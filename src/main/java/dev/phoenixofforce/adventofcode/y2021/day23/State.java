package dev.phoenixofforce.adventofcode.y2021.day23;

import dev.phoenixofforce.adventofcode.solver.ArrayUtils;
import dev.phoenixofforce.adventofcode.solver.Direction;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import lombok.Getter;

import java.util.*;

public class State {

    static Map<Character, Integer> costs = Map.of('A', 1, 'B', 10, 'C', 100, 'D', 1000);

    static Map<Character, Integer> roomX = Map.of('A', 3, 'B', 5, 'C', 7, 'D', 9);

    private final Set<Vec3L> characterPositions;

    private final char[][] map;

    @Getter
    private final long score;

    public State(char[][] map, long score) {
        this.map = map;
        this.score = score;

        characterPositions = new HashSet<>();
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[0].length; x++) {
                if (isFrog(map[y][x])) {
                    characterPositions.add(new Vec3L(x, y));
                }
            }
        }
    }

    private boolean isFrog(char c) {
        return !List.of('.', '#', ' ').contains(c);
    }

    public List<State> getStates() {
        List<State> out = new LinkedList<>();

        for (Vec3L p : characterPositions) {
            char c = map[(int) p.y][(int) p.x];

            if (isFrog(c)) {
                if (isHome(p, c)) continue;

                Set<Vec3L> moves = getAllMoves(p);
                if (p.y != 1) {
                    for (Vec3L m : moves) {
                        if (isHall(m)) {
                            char[][] copy = ArrayUtils.copy(map);
                            copy[(int) p.y][(int) p.x] = '.';
                            copy[(int) m.y][(int) m.x] = c;
                            long moveCosts = Math.abs(m.x - p.x) + Math.abs(m.y - p.y);
                            moveCosts *= costs.get(c);

                            out.add(new State(copy, moveCosts + score));
                        }
                    }
                } else {
                    for (Vec3L m : moves) {
                        if (isHome(m, c)) {
                            int dy = 1;
                            while (map[(int) m.y + dy][(int) m.x] == '.' && isHome(new Vec3L(m.x, m.y + dy), c)) {
                                dy++;
                            }
                            dy--;

                            Vec3L m2 = new Vec3L(m.x, m.y + dy);

                            char[][] copy = ArrayUtils.copy(map);
                            copy[(int) p.y][(int) p.x] = '.';
                            copy[(int) m2.y][(int) m2.x] = c;
                            long moveCosts = Math.abs(m2.x - p.x) + Math.abs(m2.y - p.y);
                            moveCosts *= costs.get(c);

                            List<State> realOut = new ArrayList<>();
                            realOut.add(new State(copy, moveCosts + score));
                            return realOut;
                        }
                    }
                }
            }
        }

        return out;
    }

    boolean isHome(Vec3L m, char c) {
        if (!(m.x == roomX.get(c) && m.y > 1)) return false;
        for (int i = -3; i <= 3; i++) {
            if (!(m.y + i > 1 && m.y + i < map.length - 1)) continue;

            char o = map[(int) m.y + i][(int) m.x];
            if (isFrog(o)) {
                if (o != c) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean isHall(Vec3L p) {
        if (p.y != 1) return false;
        if (map[(int) p.y][(int) p.x] != '.') return false;
        if (map[(int) p.y + 1][(int) p.x] != '#') return false;

        return true;
    }

    private Set<Vec3L> getAllMoves(Vec3L start) {
        Set<Vec3L> out = new HashSet<>();
        List<Vec3L> open = new ArrayList<>(getNeighbors(start));

        while (!open.isEmpty()) {
            Vec3L p = open.remove(0);
            if (!out.contains(p)) {
                out.add(p);
                open.addAll(getNeighbors(p));
            }
        }

        return out;
    }

    private List<Vec3L> getNeighbors(Vec3L position) {
        List<Vec3L> out = new ArrayList<>(4);

        List<Vec3L> positions = Direction.getNeighbors4(position);
        for (Vec3L position1 : positions) {
            if (map[(int) position1.y][(int) position1.x] == '.') out.add(position1);
        }

        return out;
    }

    public boolean isEnd() {
        boolean allAs = map[2][3] == 'A' && map[3][3] == 'A';
        boolean allBs = map[2][5] == 'B' && map[3][5] == 'B';
        boolean allCs = map[2][7] == 'C' && map[3][7] == 'C';
        boolean allDs = map[2][9] == 'D' && map[3][9] == 'D';

        if (map.length > 5) {
            allAs &= map[4][3] == 'A' && map[5][3] == 'A';
            allBs &= map[4][5] == 'B' && map[5][5] == 'B';
            allCs &= map[4][7] == 'C' && map[5][7] == 'C';
            allDs &= map[4][9] == 'D' && map[5][9] == 'D';
        }

        return allAs && allBs && allCs && allDs;
    }

    public long getHeuristic() {
        long out = 0;

        for (Vec3L p : characterPositions) {
            char c = map[(int) p.y][(int) p.x];

            long moves = 0;
            moves += Math.abs(p.y - 1) * 2;
            moves += Math.abs(p.x - roomX.get(c));

            out += moves * costs.get(c);
        }

        return out;
    }

    @Override
    public String toString() {
        return ArrayUtils.toString(map);
    }

    @Override
    public boolean equals(Object o2) {
        if (o2 instanceof State s) {
            return s.toString().equals(this.toString());
        }

        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(toString());
    }
}
