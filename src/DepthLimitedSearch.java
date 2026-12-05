//AI Assisted

//Depth-limited search (DLS) from the paper.
//Starting from a node on the front BFS frontier, go down limitDFS more moves
//and check each cube against the back tree built from the solved cube.
//A match means: front path + back-tree path to solved = full solution.

import java.util.List;

public final class DepthLimitedSearch extends Search {
    //the back tree we look cubes up in
    private final BackTree backTree;
    //how many moves DFS may go below the node it starts from
    private final int limitDFS;
    //true: check the back tree at every depth (can find shorter solutions)
    //false: check only at the bottom level, exactly like the paper
    private final boolean checkEveryDepth;

    //default: check at every depth
    public DepthLimitedSearch(SearchConfig config, CostFunction costFunction, BackTree backTree) {
        this(config, costFunction, backTree, true);
    }

    public DepthLimitedSearch(SearchConfig config, CostFunction costFunction, BackTree backTree,
                              boolean checkEveryDepth) {
        super(costFunction);
        this.backTree = backTree;
        this.limitDFS = config.limitDFS();
        this.checkEveryDepth = checkEveryDepth;
    }

    //run DLS from one node. Returns the full list of moves from the root of the
    //front tree to solved, or null if nothing was found within limitDFS moves
    public Move[] solve(SearchNode root) {
        return dls(root, limitDFS);
    }

    //run DLS from every node on the BFS frontier, stopping at the first solution
    public Move[] solve(List<SearchNode> frontier) {
        for (SearchNode root : frontier) {
            Move[] solution = dls(root, limitDFS);
            if (solution != null) {
                return solution;
            }
        }
        return null;
    }

    //remaining = how many more moves we are allowed to go down from this node
    private Move[] dls(SearchNode node, int remaining) {
        //look the cube up in the back tree at the bottom level, or at every depth if enabled
        if (remaining == 0 || checkEveryDepth) {
            SearchNode match = backTree.find(node.cube());
            if (match != null) {
                //node.path() = moves from the front root to this node
                //match.pathToRoot() = moves from the matching cube to solved
                return join(node.path(), match.pathToRoot());
            }
        }

        //depth limit reached: stop going deeper and back up
        if (remaining == 0) {
            return null;
        }

        //try every child (children() skips same-face moves)
        for (SearchNode child : children(node)) {
            Move[] solution = dls(child, remaining - 1);
            //a solution was found deep down, so pass it straight back up and stop searching
            if (solution != null) {
                return solution;
            }
        }
        return null;
    }

    //glue two move arrays together into one
    private static Move[] join(Move[] first, Move[] second) {
        Move[] all = new Move[first.length + second.length];
        System.arraycopy(first, 0, all, 0, first.length);
        System.arraycopy(second, 0, all, first.length, second.length);
        return all;
    }
}
