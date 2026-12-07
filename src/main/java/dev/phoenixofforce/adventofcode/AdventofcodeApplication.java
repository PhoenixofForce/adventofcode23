package dev.phoenixofforce.adventofcode;

import dev.phoenixofforce.adventofcode.meta.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

import jakarta.annotation.PostConstruct;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
@SpringBootApplication
public class AdventofcodeApplication {

    static void main(String[] args) {
        new SpringApplicationBuilder(AdventofcodeApplication.class)
            .headless(false)
            .run(args);
    }

    private final ApplicationContext context;

    private final List<Puzzle> puzzles;

    private final InputFetcher fetcher;

    private final CodeGenerator generator;

    @Value("${skipAutoRun:false}")
    private boolean skipAutoRun;

    @Value("${day:9}")
    private int day;

    @Value("${year:2025}")
    private int year;

    public static void run(int day, int year) {
        new SpringApplicationBuilder(AdventofcodeApplication.class)
            .headless(false)
            .run("--day=" + day, "--year=" + year);
    }

    @PostConstruct
    public void run() {
        if (skipAutoRun) {
            return;
        }

        LocalDate today = LocalDate.now();
        if (today.getMonthValue() == 12 && (day < 0 || day >= 26 || year < 2015)) {
            day = today.getDayOfMonth();
            year = today.getYear();
        }

        if (day < 0 || day >= 26 || year < 2015) {
            log.error("Invalid date provided");
            return;
        }
        if (year >= 2025 && day > 12) {
            log.error("Invalid date provided");
            return;
        }

        if (day == 0) {
            solveYear(year);
        } else {
            solveSingleDay(day, year);
        }

        ((ConfigurableApplicationContext) context).close();
        System.exit(0);
    }

    private void solveSingleDay(int day, int year) {
        PuzzleInput input = grabInput(day, year, true);
        DaysSolution solution = solveRiddle(day, year, input, true);
        if (solution == null) return;

        String lastSolution;
        int part = 1;

        printHeader(day, year);
        printSolution(part, solution.part1Solution, solution.part1Duration);
        Clipboard.save(solution.part1Solution());
        lastSolution = solution.part1Solution;

        if (!(solution.part2Solution() == null || solution.part2Solution().isBlank())) {
            part = 2;
            printSolution(part, solution.part2Solution, solution.part2Duration);
            lastSolution = solution.part2Solution;
        }

        if (!(lastSolution != null && !lastSolution.isBlank() && !"0".equals(lastSolution))) {
            log.info("");
            return;
        }

        log.info("Do you want to upload the solution {} automatically? (y/N)", lastSolution);
        String uploadSolution = TimedInput.getChoiceWithTimeout(7);

        if (uploadSolution == null || uploadSolution.isEmpty() || uploadSolution.toLowerCase().charAt(0) != 'y') {
            return;
        }

        String response = fetcher.postAnswer(day, year, part, lastSolution);
        log.info("");
        log.info(response.trim());
        log.info("");
    }

    public void solveYear(int year) {
        List<DaysSolution> solutions = new ArrayList<>();
        for (int day = 1; day <= 25; day++) {
            PuzzleInput input = grabInput(day, year, false);
            DaysSolution solution = solveRiddle(day, year, input, false);
            solutions.add(solution);

            if (solution == null) continue;
            log.info("");
            log.info("=".repeat(50));
            log.info("Day {}", dayAsString(day));
            log.info("=".repeat(50));
            log.info("");

        }

        for (int day = 1; day <= 25; day++) {
            DaysSolution solution = solutions.get(day - 1);
            if (solution == null) continue;

            log.info("Day {}", dayAsString(day));
            log.info("\tPart 1({}): |{}|", TimeUtil.parseTime(solution.part1Duration), solution.part1Solution);
            log.info("\tPart 2({}): |{}|", TimeUtil.parseTime(solution.part2Duration), solution.part2Solution);
        }

        log.info("");
        log.info(
            "Total: {}",
            TimeUtil.parseTime(solutions.stream().mapToDouble(e -> e.part1Duration + e.part2Duration).sum()));
    }

    private PuzzleInput grabInput(int day, int year, boolean logFiles) {
        boolean isNew = false;
        if (!FileUtils.doesFileExist(day, year)) {
            FileUtils.createInputFile(day, year);
            isNew = true;
        }

        if ((isNew || FileUtils.getFile(day, year).get().length() == 0)) {
            String input = fetcher.getInputFromSite(day, year, logFiles);
            FileUtils.write2file(FileUtils.getFile(day, year).get(), input);
        }

        return new PuzzleInput(day, year);
    }

    private DaysSolution solveRiddle(int day, int year, PuzzleInput input, boolean generate) {
        String packageSuffix = CodeGenerator.getPackageSuffixForDay(day, year);

        Optional<Puzzle> optionalPuzzle = puzzles.stream()
            .filter(p -> p.getClass().getPackageName().endsWith(packageSuffix))
            .findFirst();

        if (generate) {
            generator.generateDay(day, year);
        }

        if (optionalPuzzle.isEmpty()) {
            if (generate) {
                log.error("No puzzle solver found in {}, generating template", packageSuffix);
            }
            return null;
        }

        Puzzle today = optionalPuzzle.get();

        long start = System.nanoTime();
        String part1Solution = today.solvePart1(input).toString();
        double part1Duration = (System.nanoTime() - start) * 0.000001;
        printSolution(1, part1Solution, part1Duration);

        start = System.nanoTime();
        String part2Solution = today.solvePart2(input).toString();
        double part2Duration = (System.nanoTime() - start) * 0.000001;

        return new DaysSolution(part1Solution, part1Duration, part2Solution, part2Duration);
    }

    private void printHeader(int day, int year) {
        log.info("====================");
        log.info("=    {}.12.{}    =", dayAsString(day), year);
        log.info("====================");
    }

    private void printSolution(int part, String solution, double durationInMillis) {
        log.info("Part {} ({})", part, TimeUtil.parseTime(durationInMillis));
        log.info("|{}|", solution);
        log.info("");
        Clipboard.save(solution);
    }

    private String dayAsString(int day) {
        String dayString = day + "";
        if (dayString.length() == 1) dayString = "0" + dayString;
        return dayString;
    }

    private record DaysSolution(String part1Solution, double part1Duration,
        String part2Solution, double part2Duration) {

    }

}
