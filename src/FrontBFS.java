//Logan

//handles Front BFS implementaion from the paper
//starts with a scrambled cube and searches through every reachable state with BFS
//returns either a solution or the level at limitBFS to move to DLS

//lists
import java.util.ArrayList;
import java.util.List;
//queues
import java.util.Queue;
import java.util.ArrayDeque;

//FrontBFS class extends Search just like Back-Tree
public final class FrontBFS extends Search {
    //define the limitBFS from the config so we can use it within this class
    //without passing in the config
    private final int limitBFS;
    //BackTree definition for Experiment
    private final BackTree backTree;

    //constructor takes in config and costfunction
    public FrontBFS(SearchConfig config, CostFunction costFunction) {
        //initialize the cost function with super
        super(costFunction);
        //give limitBFS to the object
        this.limitBFS = config.limitBFS();
        this.backTree = null;
    }

    //constructor with back tree
    public FrontBFS(SearchConfig config, CostFunction costFunction, BackTree backTree) {
        super(costFunction);
        this.limitBFS = config.limitBFS();
        this.backTree = backTree;
    }

    //define the BFS search function
    //this will return a Result type defined below
    //this is either the moves to solve the cube or the list of the SearchNodes
    //to pass to DLS that are at the limitBFS depth level
    public Result search(Cube scrambled) {
        //define the queue for BFS
        Queue<SearchNode> queue = new ArrayDeque<>();
        //create a list that stores the nodes at the depth limit for DLS
        List<SearchNode> depthLimitNodes = new ArrayList<>();
        //start with a scrambled cube passed into the search
        //with depth 0 and add to the queue
        queue.add(new SearchNode(scrambled));

        //loop while the queue is not empty
        while (!queue.isEmpty()) {
            //remove from the queue
            SearchNode node = queue.remove();
            //we are using the WrongStickerCost by default which is defined by the paper
            //so a cost == 0 means every sticker is correct
            if (costFunction.cost(node.cube()) == 0) {
                //return the solving moves (the path as defined by SearchNode class)
                //also return an empty list for depthLimitNodes so DLS doesnt run
                return new Result(node.path(), new ArrayList<>());
            }
            //check if the back tree is present and quickly check to see if we can skip DLS
            //this is for experiment
            if (backTree != null) {
                //look for the cube state in the back tree
                SearchNode match = backTree.find(node.cube());
                //if there was a match
                if (match != null) {
                    //combine the front path with the matching nodes path to solved
                    Move[] solution = join(node.path(), match.pathToRoot());
                    return new Result(solution, new ArrayList<>());
                }
            }
            //check if the depth is at the limitBFS
            if (node.depth() == limitBFS) {
                //add the node to the depthLimitNodes list
                depthLimitNodes.add(node);
            } else {
                //otherwise, get the children with the inherited method from Search.java
                queue.addAll(children(node));
            }
        }

        //no solution was found, return the depthLimitNodes for DLS
        //pass null in for the solution
        return new Result(null, depthLimitNodes);
    }

    //class that defines what a Result object is
    //had googled what the best way to return both arrays was and got this Result class object idea
    public static final class Result {
        //define the Move array that holds the solution if found
        private final Move[] solution;
        //define the depthLimitNodes list of SearchNodes for DLS
        private final List<SearchNode> depthLimitNodes;

        //constructor
        //NOTE: Defined as private for now since only FrontBFS uses it but if wanted to extend program might need to make this public
        private Result(Move[] solution, List<SearchNode> depthLimitNodes) {
            this.solution = solution;
            this.depthLimitNodes = depthLimitNodes;
        }

        //getters
        public Move[] solution() {
            return solution;
        }
        public List<SearchNode> depthLimitNodes() {
            return depthLimitNodes;
        }
    }

    //join helper function from DLS (for back tree experiment)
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
