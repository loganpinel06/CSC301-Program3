//Sofija

//AI Assisted - Had AI help add in the Stage for our experiment to see if allowing
//frontbfs to check the backtree would skip DLS and save time
//this Stage was needed to keep a counter in the benchmark

//Ties the three parts of the paper together:
//front BFS -> depth-limited search -> back tree.
//The back tree is built ONCE when the Solver is created and reused for every solve.
//paper builds everytime but building it once and reusing should save space and performance

public final class Solver {
    //define the FrontBFS and DLS objects
    private final FrontBFS frontBFS;
    private final DepthLimitedSearch dls;

    //which part of the search found the last solution (AI Generated, used by the benchmark statistics)
    public enum Stage { FRONT_BFS, DLS, NOT_FOUND }
    private Stage lastStage = Stage.NOT_FOUND;
    
    //constructor
    public Solver(SearchConfig config, CostFunction costFunction) {
        //build the back tree once, from the solved cube
        BackTree backTree = new BackTree(config, costFunction);
        this.frontBFS = new FrontBFS(config, costFunction, backTree);
        this.dls = new DepthLimitedSearch(config, costFunction, backTree);
    }
    
    //solve method that runs the algorithms according to the paper in order to "solve" the cube
    //returns the moves that solve the cube, or null if it is out of reach
    //(reach = limitBFS + limitDFS + limitHash moves)
    public Move[] solve(Cube scrambled) {
        //step 1: BFS from the scrambled cube
        FrontBFS.Result result = frontBFS.search(scrambled);
        //BFS may already have found the solution
        if (result.solution() != null) {
            lastStage = Stage.FRONT_BFS;
            return result.solution();
        }
        //step 2: DLS from every node on the BFS frontier, matching against the back tree
        Move[] solution = dls.solve(result.depthLimitNodes());
        lastStage = solution != null ? Stage.DLS : Stage.NOT_FOUND;
        return solution;
    }

    //which stage found the solution in the most recent solve() call (AI Generated, for the benchmark)
    public Stage lastStage() {
        return lastStage;
    }
}
