//back-tree implementation from paper

//had to use google to determine how to import the needed Queue and Hashmaps
//lists
import java.util.ArrayList;
import java.util.List;
//maps
import java.util.Map;
import java.util.HashMap;
//queues
import java.util.Queue;
import java.util.ArrayDeque;

//class definition which extends Search
public final class BackTree extends Search {
    //create a map with keys = costs and values = search nodes
    //like the paper suggests
    private final Map<Integer, List<SearchNode>> nodesByCost = new HashMap<>();

    //constructor takes in the config settings (limits) and cost function
    public BackTree(SearchConfig config, CostFunction costFunction) {
        //pass the costFunction to the search constructor with super
        super(costFunction);
        //build the tree from the solved cube through the limitHash depth
        build(config.limitHash()); 
    }

    //build function that generates and stores all back-tree nodes through limitHash
    //utilizing a BFS approach
    private void build(int limitHash) {
        //define the queue used for BFS
        Queue<SearchNode> queue = new ArrayDeque<>();
        //add the solved cube as the root node at depth 0
        queue.add(new SearchNode(Cube.solved()));

        //loop while there is still a queue
        while (!queue.isEmpty()) {
            //remove the oldest queued node so search is BFS
            SearchNode node = queue.remove();
            //calculate the cost of the nodes cube
            int cost = costFunction.cost(node.cube());
            //check for this cost in the HashMap and get the list associated with it
            List<SearchNode> mapList = nodesByCost.get(cost);
            //check if the cost didnt have a list yet
            if (mapList == null) {
                //create an empty list for nodes with this cost
                mapList = new ArrayList<>();
                //map the new list with the cost in the HashMap
                nodesByCost.put(cost, mapList);
            }
            //store the node in the list with this cost in the HashMap
            mapList.add(node);
            
            //generate the children for this node if the limitHash allows
            if (node.depth() < limitHash) {
                //get the children and add to queue
                //this uses the children method defined in the abstract Search.java
                queue.addAll(children(node));
            }
        }
    } 
    //function to search for a specific cube state
    public SearchNode find(Cube cube) {
        //get the passed in cubes cost
        int cost = costFunction.cost(cube);
        //get the list from the HashMap that fits the cost
        List<SearchNode> mapList = nodesByCost.get(cost);
        //check if the mapList didn't exist
        if (mapList == null) {
            //this means there wasnt a matching cube so return null
            return null;
        }
        //loop through each SearchNode in the mapList
        for (SearchNode node : mapList) {
            //check if the node equals the passed in cube state
            if (node.cube().equals(cube)) {
                //return the matching node
                return node;
            }
        }
        //otherwise there was no match so return null
        return null;
    }

    //method to check the size of the lists within the map for a specific cost
    //recommended by AI for my BackTreeTests file
    public int countAtCost(int cost) {
        //get the map list
        List<SearchNode> mapList = nodesByCost.get(cost);
        //check if empty
        if (mapList == null) {
            return 0;
        }
        return mapList.size();
    }
}
