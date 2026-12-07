package dev.phoenixofforce.adventofcode.meta;

import dev.phoenixofforce.adventofcode.solver.Vec3L;

import lombok.Getter;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Getter
public class PuzzleInput {

    private String file = "";

    private final List<String> lines = new ArrayList<>();

    private final List<String> paragraphs = new ArrayList<>();

    private final List<List<String>> paragraphsAsList = new ArrayList<>();

    public PuzzleInput(int day, int year) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(FileUtils.getFile(day, year).get()));

            String line = reader.readLine();
            List<String> linesInput = new ArrayList<>();

            while (line != null) {
                linesInput.add(line);
                line = reader.readLine();
            }

            setup(linesInput);
            reader.close();
        } catch (FileNotFoundException ignored) {
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public PuzzleInput(List<String> lines) {
        setup(lines);
    }

    private PuzzleInput(String file, List<String> lines, List<String> paragraphs) {
        this.file = file;
        this.lines.addAll(lines);
        this.paragraphs.addAll(paragraphs);
    }

    private void setup(List<String> linesInput) {
        String currentParagraph = "";
        List<String> currentParagraphList = new ArrayList<>();

        for (String line : linesInput) {
            if (line.isEmpty()) {
                paragraphs.add(currentParagraph.trim());
                currentParagraph = "";

                paragraphsAsList.add(currentParagraphList);
                currentParagraphList = new ArrayList<>();
            }

            file += line;
            lines.add(line);
            if (!line.isEmpty()) {
                currentParagraph += line + " ";
                currentParagraphList.add(line);
            }
        }

        if (!currentParagraph.isEmpty()) paragraphs.add(currentParagraph);
        if (!currentParagraphList.isEmpty()) paragraphsAsList.add(currentParagraphList);
    }

    public PuzzleInput mapLines(Function<String, String> mapper) {
        return new PuzzleInput(
            lines.stream()
                .map(mapper)
                .toList());
    }

    public char getChar(long x, long y) {
        return lines.get((int) y).charAt((int) x);
    }

    public char getChar(Vec3L pos) {
        return getChar(pos.x, pos.y);
    }

    public void setChar(long x, long y, char c) {
        StringBuilder newLine = new StringBuilder(lines.get((int) y));
        newLine.setCharAt((int) x, c);

        this.lines.set((int) y, newLine.toString());
    }

    public void setChar(Vec3L pos, char c) {
        this.setChar(pos.x, pos.y, c);
    }

    public char getCharOrElseDot(Vec3L pos) {
        return getCharOrElse(pos, '.');
    }

    public char getCharOrElse(Vec3L pos, char defaultChar) {
        if (!inbounds(pos)) return defaultChar;
        return getChar(pos.x, pos.y);
    }

    public char getCharTranscending(long x, long y) {
        Vec3L mapped = mapInbounds(new Vec3L(x, y));
        return getChar(mapped.x, mapped.y);
    }

    public Vec3L mapInbounds(Vec3L in) {
        return new Vec3L(Math.floorMod(in.x, width()), Math.floorMod(in.y, height()));
    }

    public boolean inbounds(long x, long y) {
        return 0 <= x && x < width() &&
            0 <= y && y < height();
    }

    public boolean inbounds(Vec3L pos) {
        return inbounds(pos.x, pos.y);
    }

    public long width() {
        return lines.getFirst().length();
    }

    public long height() {
        return lines.size();
    }

    public char[][] toArray() {
        char[][] map = new char[(int) height()][(int) width()];
        for (int x = 0; x < width(); x++) {
            for (int y = 0; y < height(); y++) {
                map[y][x] = getChar(x, y);
            }
        }
        return map;
    }

    @Override
    public PuzzleInput clone() {
        return new PuzzleInput(file, lines, paragraphs);
    }
}
