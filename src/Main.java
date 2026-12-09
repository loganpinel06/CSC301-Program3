//Logan & Sofija

//AI Assisted

import java.util.Scanner;

public class Main {
    //defaults offered in the prompts (press Enter to use them)
    private static final int DEFAULT_LIMIT_BFS = 2;
    private static final int DEFAULT_LIMIT_DFS = 2;
    private static final int DEFAULT_LIMIT_HASH = 3;
    private static final int DEFAULT_SCRAMBLE_LENGTH = 7;
    private static final int DEFAULT_COUNT = 1000;
    //back trees deeper than 5 need several GB of memory (about 14.6 million nodes at depth 6)
    private static final int MAX_LIMIT = 5;
    private static final int MAX_SCRAMBLE_LENGTH = 30;

    //Run with no arguments for the interactive menu.
    //Shortcuts, handy for scripts and for repeating an experiment exactly:
    //  java -cp out Main "R U2 F'"   (solve this scramble with the default limits)
    //  java -cp out Main bench <limitBFS> <limitDFS> <limitHash> <scrambleLength> <count> [seed]
    // example (java -cp out Main bench 2 2 3 7 1000)
    public static void main(String[] args) {
        //benchmark shortcut: scramble and solve many cubes, then print timing
        if (args.length > 0 && args[0].equals("bench")) {
            Benchmark.runFromArgs(args);
            return;
        }
        //scramble shortcut: String.join glues the arguments back together, so quotes are optional
        if (args.length > 0) {
            Move[] scramble = Move.parseSequence(String.join(" ", args));
            solveAndShow(scramble, defaultConfig(), new AsciiCubeRenderer(true));
            return;
        }
        runMenu(new Prompt(new Scanner(System.in)));
    }

    //---------- interactive menu ----------

    private static void runMenu(Prompt prompt) {
        System.out.println("=== Rubik's Cube Solver (front BFS + DLS + back tree) ===");
        while (true) {
            System.out.println();
            System.out.println("1) Solve one cube (see the scramble and the solution)");
            System.out.println("2) Benchmark (scramble and solve many cubes, print timing)");
            System.out.println("3) Quit");
            int choice = prompt.readInt("Choose an option", 1, 1, 3);
            System.out.println();
            if (choice == 1) {
                runDemo(prompt);
            } else if (choice == 2) {
                runBenchmark(prompt);
            } else {
                System.out.println("Goodbye!");
                return;
            }
        }
    }

    //option 1: one scramble (typed in or random), shown before and after solving
    private static void runDemo(Prompt prompt) {
        SearchConfig config = readConfig(prompt);
        Move[] scramble = readScramble(prompt);
        boolean useColor = prompt.readYesNo("Show colors? (needs an ANSI-capable terminal)", true);
        solveAndShow(scramble, config, new AsciiCubeRenderer(useColor));
    }

    //option 2: asks for every benchmark setting, then runs it
    private static void runBenchmark(Prompt prompt) {
        System.out.println("Tip: bigger limits get slow quickly (2/2/5 takes about a minute per solve),");
        System.out.println("so try a small number of cubes first. Press Ctrl+C to stop a run.");
        SearchConfig config = readConfig(prompt);
        int length = prompt.readInt("Scramble length (moves)", DEFAULT_SCRAMBLE_LENGTH, 0, MAX_SCRAMBLE_LENGTH);
        int count = prompt.readInt("Number of cubes to solve", DEFAULT_COUNT, 1, 1_000_000);
        long seed = prompt.readLong("Random seed (same seed = same scrambles)", Benchmark.DEFAULT_SEED);
        System.out.println();
        new Benchmark(config, new WrongStickerCost()).run(length, count, seed);
    }

    //asks for the paper's three limits, shows how much work they mean,
    //and asks again if the user doesn't want to run a very large search
    private static SearchConfig readConfig(Prompt prompt) {
        while (true) {
            System.out.println("Search limits from the paper (press Enter to keep the default):");
            int bfs = prompt.readInt("  limitBFS  - BFS levels from the scrambled cube", DEFAULT_LIMIT_BFS, 0, MAX_LIMIT);
            int dfs = prompt.readInt("  limitDFS  - extra DLS levels below the BFS frontier", DEFAULT_LIMIT_DFS, 0, MAX_LIMIT);
            int hash = prompt.readInt("  limitHash - back-tree levels from the solved cube", DEFAULT_LIMIT_HASH, 0, MAX_LIMIT);
            SearchConfig config = new SearchConfig(bfs, dfs, hash);
            System.out.println("  -> " + config + ": can solve scrambles of up to " + reach(config) + " moves");
            System.out.println("  " + SearchEstimate.describe(config));
            if (!SearchEstimate.isHuge(config)) {
                return config;
            }
            System.out.println("  WARNING: that is a very large search. Each extra limitDFS level multiplies the work by about 15,");
            System.out.println("  so a single solve could take minutes, hours, or far longer.");
            if (prompt.readYesNo("  Run it anyway?", false)) {
                return config;
            }
            System.out.println();
        }
    }

    //asks for a scramble in cube notation, or makes a random one
    private static Move[] readScramble(Prompt prompt) {
        while (true) {
            String line = prompt.readLine("Scramble (e.g. R U2 F'), or press Enter for a random one: ");
            if (line.isEmpty()) {
                int length = prompt.readInt("Random scramble length (moves)", DEFAULT_SCRAMBLE_LENGTH, 0, MAX_SCRAMBLE_LENGTH);
                return new Scrambler().scramble(length);
            }
            try {
                return Move.parseSequence(line);
            } catch (IllegalArgumentException e) {
                System.out.println("  " + e.getMessage() + ". Use moves like R, U2, F' separated by spaces.");
            }
        }
    }

    //---------- shared ----------

    //solves one scramble and shows the cube before and after
    private static void solveAndShow(Move[] scramble, SearchConfig config, CubeRenderer renderer) {
        Cube cube = Cube.solved().apply(scramble);
        System.out.println();
        System.out.println("Scramble: " + Move.format(scramble));
        System.out.println(renderer.render(cube));

        //the back tree is built here, before the timer starts, so only the solve itself is timed
        Solver solver = new Solver(config, new WrongStickerCost());
        long start = System.nanoTime();
        Move[] solution = solver.solve(cube);
        long millis = (System.nanoTime() - start) / 1_000_000;

        if (solution == null) {
            System.out.println("No solution within " + config + " (reach " + reach(config) + " moves, " + millis + " ms)");
            return;
        }
        Cube result = cube.apply(solution);
        System.out.println("Solution (" + solution.length + " moves): " + Move.format(solution));
        System.out.println("Solves the cube: " + result.isSolved() + " (" + millis + " ms)");
        System.out.println(renderer.render(result));
    }

    private static SearchConfig defaultConfig() {
        return new SearchConfig(DEFAULT_LIMIT_BFS, DEFAULT_LIMIT_DFS, DEFAULT_LIMIT_HASH);
    }

    //how many moves the solver can reach: front BFS + DLS + back tree
    private static int reach(SearchConfig config) {
        return config.limitBFS() + config.limitDFS() + config.limitHash();
    }
}
