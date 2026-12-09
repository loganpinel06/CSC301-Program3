//Foundation AI Generated
//Personally, went through to understand and tweak

import java.util.Arrays;

//Benchmark mode: scrambles and solves many cubes with one SearchConfig, then prints timing.
//Run with: java -cp out Main bench <limitBFS> <limitDFS> <limitHash> <scrambleLength> <count> [seed]
//Example:  java -cp out Main bench 2 2 3 7 1000
public final class Benchmark {
    //solves run before timing starts, so Java's JIT compiler has warmed up and early solves aren't unfairly slow
    private static final int WARMUP_SOLVES = 20;
    //default seed, so the same command always solves the same scrambles
    public static final long DEFAULT_SEED = 2026L;

    private static final String USAGE =
        "Usage: java -cp out Main bench <limitBFS> <limitDFS> <limitHash> <scrambleLength> <count> [seed]\n"
        + "Example: java -cp out Main bench 2 2 3 7 1000";

    private final SearchConfig config;
    private final CostFunction costFunction;

    public Benchmark(SearchConfig config, CostFunction costFunction) {
        this.config = config;
        this.costFunction = costFunction;
    }

    //reads the command-line arguments (args[0] is "bench") and runs the benchmark
    public static void runFromArgs(String[] args) {
        if (args.length != 6 && args.length != 7) {
            System.out.println(USAGE);
            return;
        }
        try {
            SearchConfig config = new SearchConfig(
                Integer.parseInt(args[1]), Integer.parseInt(args[2]), Integer.parseInt(args[3]));
            int scrambleLength = Integer.parseInt(args[4]);
            int count = Integer.parseInt(args[5]);
            long seed = args.length == 7 ? Long.parseLong(args[6]) : DEFAULT_SEED;
            if (count <= 0 || scrambleLength < 0) {
                System.out.println("count must be positive and scrambleLength can't be negative.\n" + USAGE);
                return;
            }
            //command-line runs have nobody to ask, so a huge search is only warned about, not stopped
            System.out.println(SearchEstimate.describe(config));
            if (SearchEstimate.isHuge(config)) {
                System.out.println("WARNING: very large search; a single solve could take minutes or far longer. Press Ctrl+C to stop.");
            }
            new Benchmark(config, new WrongStickerCost()).run(scrambleLength, count, seed);
        } catch (IllegalArgumentException e) {
            //NumberFormatException (not a number) is a kind of IllegalArgumentException
            System.out.println("Invalid argument: " + e.getMessage() + "\n" + USAGE);
        }
    }

    public void run(int scrambleLength, int count, long seed) {
        int reach = config.limitBFS() + config.limitDFS() + config.limitHash();
        System.out.println("=== Benchmark: " + config + " | " + count + " scrambles of "
                           + scrambleLength + " moves | seed " + seed + " ===");
        if (scrambleLength > reach) {
            System.out.println("Note: scrambles are longer than the solver's reach (" + reach
                               + " moves), so some may not be solved.");
        }

        //1. build the solver (and its back tree) once, and time that separately from the solves
        Runtime runtime = Runtime.getRuntime();
        long buildStart = System.nanoTime();
        Solver solver = new Solver(config, costFunction);
        double buildMs = (System.nanoTime() - buildStart) / 1_000_000.0;
        //asking for garbage collection first makes the memory reading less noisy (still approximate)
        System.gc();
        long heapMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        System.out.printf("Back tree build: %.1f ms (built once, reused for every solve), heap in use after build: ~%d MB%n",
                          buildMs, heapMb);

        //2. warm-up solves on different scrambles (another seed), not timed
        Scrambler warmupScrambler = new Scrambler(seed + 1);
        for (int i = 0; i < Math.min(WARMUP_SOLVES, count); i++) {
            solver.solve(Cube.solved().apply(warmupScrambler.scramble(scrambleLength)));
        }

        //3. the timed solves
        Scrambler scrambler = new Scrambler(seed);
        long[] times = new long[count];
        int solved = 0;
        int valid = 0;
        int longerThanScramble = 0;
        //how many solves the front BFS finished on its own (via its back-tree lookup), skipping DLS entirely
        int skippedDls = 0;
        long totalMoves = 0;
        int progressStep = Math.max(1, count / 10);
        long runStart = System.nanoTime();

        for (int i = 0; i < count; i++) {
            Cube cube = Cube.solved().apply(scrambler.scramble(scrambleLength));

            long start = System.nanoTime();
            Move[] solution = solver.solve(cube);
            times[i] = System.nanoTime() - start;

            if (solution != null) {
                solved++;
                //every solution is checked, so a wrong answer can never count as a success
                if (cube.apply(solution).isSolved()) {
                    valid++;
                }
                totalMoves += solution.length;
                if (solution.length > scrambleLength) {
                    longerThanScramble++;
                }
                if (solver.lastStage() == Solver.Stage.FRONT_BFS) {
                    skippedDls++;
                }
            }
            if ((i + 1) % progressStep == 0 && i + 1 < count) {
                System.out.printf("  progress: %d/%d (%.1f s so far)%n", i + 1, count, (System.nanoTime() - runStart) / 1e9);
            }
        }

        //4. statistics
        Arrays.sort(times);
        double totalSeconds = sum(times) / 1e9;
        double avgMs = sum(times) / (double) count / 1_000_000.0;
        double medianMs = median(times) / 1_000_000.0;
        double maxMs = times[count - 1] / 1_000_000.0;
        double avgLength = solved > 0 ? totalMoves / (double) solved : 0;

        System.out.println();
        System.out.printf("Solved: %d/%d, solutions verified correct: %d/%d%n", solved, count, valid, solved);
        System.out.printf("Solve time: avg %.2f ms, median %.2f ms, max %.2f ms, total %.2f s%n",
                          avgMs, medianMs, maxMs, totalSeconds);
        System.out.printf("Solution length: avg %.2f moves, %d longer than the %d-move scramble%n",
                          avgLength, longerThanScramble, scrambleLength);
        System.out.printf("Solved by front BFS alone (skipped DLS): %d/%d, needed DLS: %d/%d%n",
                          skippedDls, solved, solved - skippedDls, solved);

        //5. one Markdown table row, ready to paste into the design diary
        System.out.println();
        System.out.println("| Config | Scramble | Count | Solved | Avg ms | Median ms | Max ms | Avg length | Longer | Skipped DLS | Build ms |");
        System.out.println("|---|---|---|---|---|---|---|---|---|---|---|");
        System.out.printf("| %s | %d | %d | %d/%d | %.2f | %.2f | %.2f | %.2f | %d | %d/%d | %.1f |%n",
                          config, scrambleLength, count, solved, count, avgMs, medianMs, maxMs,
                          avgLength, longerThanScramble, skippedDls, solved, buildMs);
    }

    private static long sum(long[] values) {
        long total = 0;
        for (long v : values) {
            total += v;
        }
        return total;
    }

    //expects a sorted array
    private static double median(long[] sorted) {
        int mid = sorted.length / 2;
        if (sorted.length % 2 == 1) {
            return sorted[mid];
        }
        return (sorted[mid - 1] + sorted[mid]) / 2.0;
    }
}
