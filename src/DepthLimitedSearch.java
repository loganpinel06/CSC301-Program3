//Sofija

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
    
    //constructors
    //NOTE: this required a CostFunction due to inheritance from Search class
    //but DLS doesnt actually use the costFunction is uses the backtree
    //backtree gets cost through backTree.find()
    
    //default: check at every depth
    public DepthLimitedSearch(SearchConfig config, CostFunction costFunction, BackTree backTree) {
        this(config, costFunction, backTree, true);
    }
    //allow checkEveryDepth to be disabled
    public DepthLimitedSearch(SearchConfig config, CostFunction costFunction, BackTree backTree, boolean checkEveryDepth) {
        super(costFunction);
        this.backTree = backTree;
        this.limitDFS = config.limitDFS();
        this.checkEveryDepth = checkEveryDepth;
    }

    //method overloading
    //run DLS from one node. Returns the full list of moves from the root of the
    //front tree to solved, or null if nothing was found within limitDFS moves
    public Move[] solve(SearchNode root) {
        return dls(root, limitDFS);
    }

    //run DLS from every node on the BFS frontier, stopping at the first solution
    public Move[] solve(List<SearchNode> frontier) {
        //loop through each node in the frontier
        //each node become its own root in a way that then runs dls
        for (SearchNode root : frontier) {
            //call dls to find a possible solution
            Move[] solution = dls(root, limitDFS);
            //if solution found return that
            if (solution != null) {
                return solution;
            }
        }
        return null;
    }
    
    //recursive DFS (DLS) implementation
    //remaining = how many more moves we are allowed to go down from this node (limitDFS)
    private Move[] dls(SearchNode node, int remaining) {
        //look the cube up in the back tree at the bottom level, or at every depth if enabled
        if (remaining == 0 || checkEveryDepth) {
            //find the matching node
            //this gets the cost of the cube and then checks the backtree HashMap for a matching SearchNode
            SearchNode match = backTree.find(node.cube());
            if (match != null) {
                //node.path() = moves from the front root (scrambled) to this node
                //match.pathToRoot() = moves from the matching cube to solved (see SearchNode.java for implementation)
                return join(node.path(), match.pathToRoot());
            }
        }
        
        //base case
        //depth limit reached: stop going deeper and back up
        if (remaining == 0) {
            //no moves left and no match was found so return null
            return null;
        }

        //try every child (children() skips same-face moves)
        for (SearchNode child : children(node)) {
            //define the solution Move array and call dls recursively on each child
            Move[] solution = dls(child, remaining - 1);
            //a solution was found deep down, so pass it straight back up and stop searching
            if (solution != null) {
                return solution;
            }
        }
        return null;
    }
    
    //join() method
    //glue two move arrays together into one
    private static Move[] join(Move[] first, Move[] second) {
        //new array to hold both first and second array
        Move[] all = new Move[first.length + second.length];
        //copy in both arrays
        System.arraycopy(first, 0, all, 0, first.length);
        System.arraycopy(second, 0, all, first.length, second.length);
        //return joined array
        return all;
    }
}
