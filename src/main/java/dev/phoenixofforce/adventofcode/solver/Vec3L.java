package dev.phoenixofforce.adventofcode.solver;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Vec3L implements Comparable<Vec3L> {

    public final long x, y, z;

    public Vec3L() {
        this(0, 0, 0);
    }

    public Vec3L(long x, long y) {
        this(x, y, 0);
    }

    public Vec3L(long x, long y, long z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vec3L add(Vec3L v) {
        return new Vec3L(this.x + v.x, this.y + v.y, this.z + v.z);
    }

    public Vec3L add(long x, long y) {
        return new Vec3L(this.x + x, this.y + y, this.z);
    }

    public Vec3L add(long x, long y, long z) {
        return new Vec3L(this.x + x, this.y + y, this.z + z);
    }

    public Vec3L add(Direction direction) {
        return add(direction.vec());
    }

    public Vec3L add(Direction direction, long length) {
        return add(direction.vec().mult(length));
    }

    public Vec3L sub(Vec3L v) {
        return new Vec3L(this.x - v.x, this.y - v.y, this.z - v.z);
    }

    public Vec3L sub(long x, long y) {
        return new Vec3L(this.x - x, this.y - y, this.z);
    }

    public Vec3L sub(long x, long y, long z) {
        return new Vec3L(this.x - x, this.y - y, this.z - z);
    }

    public Vec3L mult(long r) {
        return new Vec3L(this.x * r, this.y * r, this.z * r);
    }

    public Vec3L mult(double r) {
        return new Vec3L(Math.round(this.x * r), Math.round(this.y * r), Math.round(this.z * r));
    }

    public Vec3L div(long r) {
        return new Vec3L(this.x / r, this.y / r, this.z / r);
    }

    public Vec3L div(double r) {
        return new Vec3L(Math.round(this.x / r), Math.round(this.y / r), Math.round(this.z / r));
    }

    public Vec3L pow(double e) {
        return new Vec3L(
            Math.round(Math.pow(this.x, e)),
            Math.round(Math.pow(this.y, e)),
            Math.round(Math.pow(this.z, e)));
    }

    public long scalar(Vec3L second) {
        return second.x * this.x + second.y * this.y + second.z * this.z;
    }

    public long cross(Vec3L v) {
        return this.x * v.y - this.y * v.x;
    }

    public Vec3L cross3d(Vec3L v) {
        return new Vec3L(
            this.y * v.z - this.z * v.y,
            this.z * v.x - this.x * v.z,
            this.x * v.y - this.y * v.x);
    }

    public double distanceTo(Vec3L v) {
        return this.sub(v).length();
    }

    public long manhattanTo(Vec3L v) {
        return this.sub(v).manhattan();
    }

    public long manhattan() {
        return Math.abs(x) + Math.abs(y) + Math.abs(z);
    }

    public double length() {
        return Math.sqrt(Math.pow(x, 2) + Math.pow(y, 2) + Math.pow(z, 2));
    }

    public Vec3L normalize() {
        double l = length();
        if (l != 0) return div(l);
        return new Vec3L();
    }

    public Vec3L normalize(double norm) {
        double l = length();
        if (l != 0) return mult(norm / l);
        return new Vec3L();
    }

    public Vec3L normalizeMin(double norm) {
        if (length() > norm) return normalize(norm);
        return this;
    }

    public Vec3L normalizeMax(double norm) {
        if (length() < norm) return normalize(norm);
        return this;
    }

    public double degAngle() {
        return degAngle(new Vec3L(1, 0));
    }

    public double radAngle() {
        return radAngle(new Vec3L(1, 0));
    }

    public double degAngle(Vec3L second) {
        return Math.toDegrees(radAngle(second));
    }

    public double radAngle(Vec3L second) {
        return -Math.atan2(this.x * second.y - this.y * second.x, this.x * second.x + this.y * second.y);
    }

    public double degAngle(Vec3L origin, Vec3L heading) {
        return this.sub(origin).degAngle(heading);
    }

    public double radAngle(Vec3L origin, Vec3L heading) {
        return this.sub(origin).radAngle(heading);
    }

    public Vec3L min(long x1, long y1) {
        return new Vec3L(Math.min(this.x, x1), Math.min(this.y, y1), this.z);
    }

    public Vec3L min(long x1, long y1, long z1) {
        return new Vec3L(Math.min(this.x, x1), Math.min(this.y, y1), Math.min(this.z, z1));
    }

    public Vec3L min(long v) {
        return min(v, v, v);
    }

    public Vec3L max(long x1, long y1) {
        return new Vec3L(Math.max(this.x, x1), Math.max(this.y, y1), this.z);
    }

    public Vec3L max(long x1, long y1, long z1) {
        return new Vec3L(Math.max(this.x, x1), Math.max(this.y, y1), Math.max(this.z, z1));
    }

    public Vec3L max(long v) {
        return max(v, v, v);
    }

    public Vec3L degRotate(double deg) {
        return radRotate(Math.toRadians(deg));
    }

    public Vec3L radRotate(double rad) {
        double s = Math.sin(rad);
        double c = Math.cos(rad);

        double newX = x * c - y * s;
        double newY = x * s + y * c;
        return new Vec3L(Math.round(newX), Math.round(newY), this.z);
    }

    public Vec3L degRotateAround(Vec3L middle, double deg) {
        return radRotateAround(middle, Math.toRadians(deg));
    }

    public Vec3L radRotateAround(Vec3L middle, double rad) {
        return sub(middle).radRotate(rad).add(middle);
    }

    @Override
    public Vec3L clone() {
        return new Vec3L(x, y, z);
    }

    @Override
    public int compareTo(Vec3L o) {
        if (this.x != o.x) return Long.compare(this.x, o.x);
        if (this.y != o.y) return Long.compare(this.y, o.y);
        return Long.compare(this.z, o.z);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Vec3L b) {
            return x == b.x && y == b.y && z == b.z;
        }
        return false;
    }

    @Override
    public int hashCode() {
        long hash = 17L;
        hash = hash * 31 + Long.hashCode(x);
        hash = hash * 31 + Long.hashCode(y);
        hash = hash * 31 + Long.hashCode(z);

        return Long.hashCode(hash);
    }

    @Override
    public String toString() {
        return "(" + x + " | " + y + (z != 0 ? " | " + z : "") + ")";
    }

    public static Vec3L degToVec(double deg, double length) {
        return radToVec(Math.toRadians(deg), length);
    }

    public static Vec3L radToVec(double rad, double length) {
        return new Vec3L(Math.round(Math.cos(rad) * length), Math.round(Math.sin(rad) * length));
    }

    public static Vec3L getOrthogonalVector(Vec3L v) {
        return new Vec3L(v.y, -v.x, v.z);
    }

    /*
     * 2 or 3 numbers separated by a non-alphanumerical character (must be the same delimiter each time)
     * [2; 3; 4] allowed -> (2 | 3 | 4)
     * [2; 3, 4] allowed but can be misleading -> (2 | 3)
     * 2;3 allowed -> (2 | 3)
     */
    private static final Pattern PATTERN = Pattern.compile("(-?\\d+)([^A-Za-z0-9-]+)(-?\\d+)(?:\\2(-?\\d+))?");

    public static Vec3L parse(String s) {
        Matcher matcher = PATTERN.matcher(s);

        List<Long> foundNumbers = new ArrayList<>();
        if (matcher.find()) {
            foundNumbers.add(Long.parseLong(matcher.group(1)));
            foundNumbers.add(Long.parseLong(matcher.group(3)));
            if (matcher.group(4) != null) foundNumbers.add(Long.parseLong(matcher.group(4)));
        }
        if (foundNumbers.size() == 2) return new Vec3L(foundNumbers.get(0), foundNumbers.get(1));
        if (foundNumbers.size() == 3) return new Vec3L(foundNumbers.get(0), foundNumbers.get(1), foundNumbers.get(2));
        throw new IllegalArgumentException(
            "Could not parse string " + s + " found " + foundNumbers.size() + " numbers: " + foundNumbers);
    }
}
