//Sofija

//AI Assisted

//Ties the three parts of the paper together:
//front BFS -> depth-limited search -> back tree.
//The back tree is built ONCE when the Solver is created and reused for every solve.
//paper builds everytime but building it once and reusing should save space and performance

public final class Solver {
    //define the FrontBFS and DLS objects
    private final FrontBFS frontBFS;
    private final DepthLimitedSearch dls;
    
    //constructor
    public Solver(SearchConfig config, CostFunction costFunction) {
        //build the back tree once, from the solved cube
        BackTree backTree = new BackTree(config, costFunction);
        this.frontBFS = new FrontBFS(config, costFunction);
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
            return result.solution();
        }
        //step 2: DLS from every node on the BFS frontier, matching against the back tree
        return dls.solve(result.depthLimitNodes());
    }
}
