package dev.phoenixofforce.adventofcode.meta;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;

import java.io.*;

@Component
public class CodeGenerator {

    @Value("${aoc.intellij}")
    private String pathToIntellij;

    @Value("${useIntellij:false}")
    private boolean openIntellij;

    public void generateDay(int day, int year) {
        String basePath = "src/main/java/dev/phoenixofforce/adventofcode/";
        String testPath = "src/test/java/dev/phoenixofforce/adventofcode/";
        String testCasePath = "src/test/resources/";

        String dayStr = (day < 10 ? "0" : "") + day;
        String targetForSolver = basePath + getFolderForDay(day, year) + "/Day" + dayStr + "_" + year + ".java";

        copy(
            day,
            year,
            "classpath:Template.java",
            targetForSolver);
        copy(
            day,
            year,
            "classpath:TemplateTest.java",
            testPath + getFolderForDay(day, year) + "/Day" + dayStr + "_" + year + "Test.java");
        copy(day, year, "classpath:testCaseTemplate", testCasePath + getFolderForDay(day, year) + "/part1_1");
        copy(day, year, "classpath:testCaseTemplate", testCasePath + getFolderForDay(day, year) + "/part2_1");
        openFile(new File(targetForSolver));
    }

    private void copy(int day, int year, String templateSource, String templateTarget) {
        try {
            String dayStr = (day < 10 ? "0" : "") + day;

            File template = ResourceUtils.getFile(templateSource);
            File writeTo = new File(templateTarget);
            if (writeTo.exists()) return;

            writeTo.getParentFile().mkdirs();

            BufferedReader reader = new BufferedReader(new FileReader(template));
            BufferedWriter writer = new BufferedWriter(new FileWriter(writeTo));

            String line = reader.readLine();

            while (line != null) {
                writer.write(
                    line.replace("{{package}}", getPackageSuffixForDay(day, year))
                        .replace("{{year}}", year + "")
                        .replace("{{day_simple}}", day + "")
                        .replace("{{day}}", dayStr + "_" + year) + "\r\n");
                line = reader.readLine();
            }

            reader.close();
            writer.close();
            new ProcessBuilder("git", "add", writeTo.getPath()).start();

            openFile(writeTo);
            Thread.sleep(100);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private void openFile(File file) {
        if (!openIntellij || pathToIntellij == null || pathToIntellij.isBlank()) return;
        try {
            new ProcessBuilder(pathToIntellij, file.getAbsolutePath()).start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static String getFolderForDay(int day, int year) {
        return getPackageSuffixForDay(day, year).replace(".", "/");
    }

    public static String getPackageSuffixForDay(int day, int year) {
        String dayString = (day < 10 ? "0" : "") + day;
        return String.format("y%s.day%s", year, dayString);
    }
}
