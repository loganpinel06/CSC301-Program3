//Logan

//base for the searching algorithms
//this is so we can make use of inheritance and keep code modular (recommended by AI)

import java.util.ArrayList;
import java.util.List;

//make an abstract class as AI recommended
//had to research this a little with google
//its so this can never be created by itself, it only acts as a foundation for the other search methods
public abstract class Search {
    //define the specific cost function the search uses just incase
    //we test others later
    protected final CostFunction costFunction;

    //constructor
    protected Search(CostFunction costFunction) {
        this.costFunction = costFunction;
    }

    //generate the children that each search can explore in the cube
    protected final List<SearchNode> children(SearchNode node) {
        //define the children list
        List<SearchNode> children = new ArrayList<>();

        //loop through each move
        for (Move move : Move.values()) {
            //utilize sameFace from Move.java to prevent moves on the same face which are
            //wasteful
            if (move.sameFace(node.move())) {
                continue;
            }
            //new node representation of cube from the move to the children list
            children.add(node.child(move));
        }

        return children;
    }

}
