package dev.phoenixofforce.adventofcode.solver;

import java.util.ArrayList;
import java.util.List;

public enum Direction {

    EAST(1, 0), SOUTH(0, 1), WEST(-1, 0), NORTH(0, -1);

    private final Vec3L vec;

    Direction(long dx, long dy) {
        this.vec = new Vec3L(dx, dy);
    }

    public int getDx() {
        return (int) vec.x;
    }

    public int getDy() {
        return (int) vec.y;
    }

    public Vec3L vec() {
        return vec;
    }

    public Direction prev() {
        Direction[] vals = values();
        int pos = this.ordinal() - 1;
        if (pos < 0) pos += vals.length;
        return vals[pos];
    }

    public Direction next() {
        Direction[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }

    public List<Direction> adjacent() {
        return List.of(clockwise(), counterclockwise());
    }

    public Direction opposite() {
        return next().next();
    }

    public Direction clockwise() {
        return next();
    }

    public Direction counterclockwise() {
        return next().next().next();
    }

    public static Direction getDirection4(char in) {
        return getDirection4(in + "");
    }

    public static Direction getDirection4(String in) {
        return switch (in) {
            case ">", "R", "E" -> Direction.EAST;
            case "v", "D", "S" -> Direction.SOUTH;
            case "<", "L", "W" -> Direction.WEST;
            case "^", "U", "N" -> Direction.NORTH;
            default -> null;
        };
    }

    public static boolean isDirection(char in) {
        return isDirection(in + "");
    }

    public static boolean isDirection(String in) {
        return switch (in) {
            case ">", "R", "E", "v", "D", "S", "<", "L", "W", "^", "U", "N" -> true;
            default -> false;
        };
    }

    public static boolean isCompassDirection(char in) {
        return isCompassDirection(in + "");
    }

    public static boolean isCompassDirection(String in) {
        return switch (in) {
            case "E", "S", "W", "N" -> true;
            default -> false;
        };
    }

    public static boolean isArrowDirection(char in) {
        return isArrowDirection(in + "");
    }

    public static boolean isArrowDirection(String in) {
        return switch (in) {
            case ">", "v", "<", "^" -> true;
            default -> false;
        };
    }

    public static boolean isRelativeDirection(char in) {
        return isRelativeDirection(in + "");
    }

    public static boolean isRelativeDirection(String in) {
        return switch (in) {
            case "R", "D", "L", "U" -> true;
            default -> false;
        };
    }

    public static List<Vec3L> getNeighbors4(long x, long y) {
        return getNeighbors4(new Vec3L(x, y));
    }

    public static List<Vec3L> getNeighbors4(Vec3L v) {
        List<Vec3L> out = new ArrayList<>();
        for (Direction d : Direction.values()) {
            out.add(v.add(d));
        }
        return out;
    }
}
