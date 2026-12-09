//Foundation AI Generated
//Personally, went through to understand and tweak

//Estimates how much work a SearchConfig asks for, before running it.
//The counts follow the paper's formulas: 18 children from a root, then 15 per node
//(same-face pruning), with no duplicate removal. They are worst-case counts per solve:
//a solve that finds a match early visits fewer nodes.
public final class SearchEstimate {
    //above this many DLS nodes per solve, a run can take minutes or much longer per cube
    public static final long DLS_WARNING_THRESHOLD = 5_000_000L;

    private SearchEstimate() {
        //only static helpers, so no objects are needed
    }

    //nodes stored in the back tree (built once): 1 + 18 + 18*15 + ... up to limitHash
    public static long backTreeNodes(SearchConfig config) {
        return treeSize(config.limitHash());
    }

    //nodes on the BFS frontier (rebuilt for every solve): 18 * 15^(limitBFS - 1)
    public static long frontierNodes(SearchConfig config) {
        int depth = config.limitBFS();
        return depth == 0 ? 1 : 18 * power(15, depth - 1);
    }

    //worst-case nodes DLS visits per solve: one DLS subtree for every frontier node
    public static long dlsNodes(SearchConfig config) {
        int depth = config.limitDFS();
        long perFrontierNode;
        if (config.limitBFS() == 0) {
            //DLS starts at the scrambled cube itself, which has 18 children
            perFrontierNode = treeSize(depth);
        } else {
            //frontier nodes already have a last move, so every level has 15 children
            perFrontierNode = (power(15, depth + 1) - 1) / 14;
        }
        return frontierNodes(config) * perFrontierNode;
    }

    public static boolean isHuge(SearchConfig config) {
        return dlsNodes(config) > DLS_WARNING_THRESHOLD;
    }

    //one-line summary, e.g. "back tree 4,339 nodes (built once), BFS frontier 270 nodes per solve, ..."
    public static String describe(SearchConfig config) {
        return String.format("Estimated work: back tree %,d nodes (built once), BFS frontier %,d nodes per solve, "
                             + "DLS up to %,d nodes per solve (each one also needs a back-tree lookup)",
                             backTreeNodes(config), frontierNodes(config), dlsNodes(config));
    }

    //1 + 18 + 18*15 + ... + 18*15^(depth-1): a tree from one root down to depth
    private static long treeSize(int depth) {
        return depth == 0 ? 1 : 1 + 18 * (power(15, depth) - 1) / 14;
    }

    private static long power(long base, int exponent) {
        long result = 1;
        for (int i = 0; i < exponent; i++) {
            result *= base;
        }
        return result;
    }
}
