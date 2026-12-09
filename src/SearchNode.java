//Logan

//SearchNode.java
//represents one node in a search tree (front tree or back tree as defined in paper)
//holds the cube representation within the node and links to the parent (cube representation)
//and the move that created it.
//also need to keep track of depth for later DLS

public final class SearchNode {
    //search nodes have: cube representation, parent, move that created it, depth level (aka how many moves from root)
    private final Cube cube;
    private final SearchNode parent;
    private final Move move;
    private final int depth;

    //construct the SearchNode (root)
    public SearchNode(Cube cube) {
        this(cube, null, null, 0);
    }
    
    //construct a child SearchNode
    private SearchNode(Cube cube, SearchNode parent, Move move, int depth) {
        this.cube = cube;
        this.parent = parent;
        this.move = move;
        this.depth = depth;
    }

    //create a new child SearchNode from applying the passed move
    //using Cube.apply()
    public SearchNode child(Move move) {
        //apply the new move to the cube
        //increment the depth
        return new SearchNode(cube.apply(move), this, move, depth + 1);
    }

    //method to return the path from the root to this SearchNode 
    //returns an array of the Moves used to get the this SearchNode
    public Move[] path() {
        //define the Moves array and its length is the depth
        Move[] moves = new Move[depth];
        //get the current SearchNode
        SearchNode current = this;

        //work bottom-up and back-to-front to populate the moves list 
        //(leaf -> root) (put move in end of list -> front)
        //the current child has the last move used so it should be in the end of the list
        //do this by using the length of the moves list to start at end and update ith position
        for (int i = moves.length - 1; i >= 0; i--) {
            moves[i] = current.move;
            current = current.parent;
        }

        return moves;
    }

    //method to return the path from the "leaf" to root
    //think inverse of the path() method above
    //this is for the back tree the paper describes
    //this will return basically a reverse of path along with the correct inverted moves
    public Move[] pathToRoot() {
        //define moves array and current SearchNode
        Move[] moves = new Move[depth];
        SearchNode current = this;

       //loop towards the root and populate the moves list with the inverse and update current SearchNode
        for (int i = 0; i < moves.length; i++) {
            moves[i] = current.move.inverse();
            current = current.parent;
        }

        return moves;
    }

    //getter methods
    public Cube cube() {
        return cube;
    }

    public SearchNode parent() {
        return parent;
    }

    public Move move() {
        return move;
    }

    public int depth() {
        return depth;
    }
}
