# Design Diary

### How to run in terminal

javac -d out src/*.java
java -cp out Main

### Development order (AI Suggestions)

| Phase                         | What to build                                                                                                                         | Who writes it                                | You're done when                                                                                           |
| ----------------------------- | ------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| 0. Setup                      | Folder layout, how you'll build it (plain `javac` is fine), git, a `diary.md`, a folder for AI chat logs, who in your group does what | —                                            | It compiles and runs "hello"                                                                               |
| 1. Cube state and visualizer  | `Color`, `Cube` storing the solved state, `AsciiRenderer`                                                                             | AI may help                                  | The solved cube prints correctly                                                                           |
| 2. Moves                      | `Move` enum, the 6 clockwise permutations, the 180° and counter-clockwise moves derived from them                                     | AI may help                                  | Tests pass: any move ×4 = solved; a move then its inverse = solved; (R U R' U') ×6 = solved                |
| 3. Scramble and demo skeleton | Turn notation like `"R U2 F'"` into moves; a scrambler that never turns the same face twice in a row; `Main` prints a scrambled cube  | AI may help                                  | You can scramble a cube and watch it change                                                                |
| 4. Search foundations         | `CostFunction`, `MisplacedFaceletCost`, `SearchNode`, rebuilding the path from a node                                                 | **You**                                      | Solved cube costs 0; a node at depth 3 rebuilds its 3 moves                                                |
| 5. Front BFS                  | Search to `limitBFS`, checking for cost 0                                                                                             | **You**                                      | It solves any scramble of ≤ `limitBFS` moves                                                               |
| 6. Back tree                  | BFS from the solved cube into the HashMap; matching on cost first, then the full state                                                | **You**                                      | Your table of how many states have each cost looks roughly like the paper's Table 1                        |
| 7. DLS and matching           | DLS from each front-tree edge node, looking each node up in the back tree; join the paths and invert the back-tree half               | **You**                                      | It solves scrambles up to the combined limit, and applying the printed solution really does solve the cube |
| 8. Benchmark and experiments  | Benchmark mode; try different limits, pruning on or off, and different representations or cost functions                              | Benchmark: AI may help. Experiments: **you** | The diary has tables of results                                                                            |
| 9. Cleanup and video          | Javadoc, README run instructions, record the video                                                                                    | —                                            | Ready to submit                                                                                            |

# Overall Design Decisions

This section describes the overall structure of our code and the design decisions we made prior to experiments and testing.
The next section "Experiments & Updates" documents any experiments we tested and updates we made to make the code better.

### Terminology

Front Tree means starting from a scrambled cube
Back Tree means starting from a solved cube

### Cube Representation

- Cube is represented in a 54 byte array which represents each "sticker" on the cube and holds a value 0-5 for the color as ordered by the enum in Color.java
  - A single face is represented by 9 consecutive entries following the face order described below
  - This decision to store the color as 0-5 is so that each color is represented by 1 single byte instead of the long ansi value that shows the color in the terminal to save memory space.
  - In Color.java there is a function to get the actual value when needed to print in the terminal
- Stickers were chosen so we could easily implement the papers suggested misplaced-sticker cost function
- Faces are stored in U (up) R (right) F (front) D (down) L (left) B (back) and is visualized in the terminal just like the image linked in the README.md
- Orientation is fixed so center stickers never move
- Cubes are immutable, this was decided to keep the program functional and so that a cube state is never lost or corrupted.
  - The apply() method which applies moves to a cube returns a new cube object
- For the graph representation a single cube state is stored in a node and an edge represents the move to the connected nodes cube state.

### Moves

- Moves allowed: clockwise, counterclockwise, and half turns (R, R', R2) this gives 18 possible moves (3 moves * 6 faces)
- Moves are defined by precomputed permutations of the 54 byte array that stores the cube state.
  - This means that the permutation of a move like R holds where the stickers end up moving to in the array (swapping indicies)
  - This has nothing to do with the actual colors just where a specific sticker on a face ends up after performing a single move
  - The color of the sticker is copied using a helper function
- Defined Inverses for each move, this decision was made so that the back tree could easily work from solved -> front by applying inverse moves.

### Cost Function

- For cost functions we defined an interface for each to follow to make the code modular and easily extendable
- One class would have been simpler but this allows someone to easily go in and create a new cost function and use it in the code
- The CostFunction.java interface defines what a cost function must have which is simply a cost() function that takes in a cube and returns an int
- We defined the WrongStickerCost.java class which extends our interface and implements the exact cost function from the paper
- Our WrongStickerCost function works by checking the center sticker and determining if the other 8 stickers on the face match or do not match the center color and update the counter accordingly for each face.
  - Center is found by getting to where the face starts in the 54 byte array representation of the cube and adding 4 to that value.
  - The function then loops through the 9 stickers on the face and updates the counter for every sticker that doesnt match the color of the center.
  - Then moves onto the next face until all faces have been checked.
  - Since the center is left out, the max cost is 48.
- A Cost of 0 represents a solved cube just like defined in the paper.

### SearchNode

- The SearchNode represents the node that stores a cube state in our graph
- SearchNodes hold the cube state, the parent SearchNode, the move that turned the parent into the current cube state, and the cubes depth level
- Also defined two methods path and pathToRoot which return a list of moves to get to the current SearchNode
- path() starts from the root and finds all the moves to get to the current SearchNodes cube state
- pathToRoot() starts from the current search node and returns a list of the moves which are inverses to get to the root cubes state. (this is for the BackTree which goes from solved to current)

### SearchConfig

- We decided to define a simple class called SearchConfig which stores the values for the limits defined by the paper
- (limitBFS, limitDFS, limitHash)
- This was designed so that the code stays modular and easy to follow and also allows for any extension if there were to be other algorithms or limits defined at a later date.
- Additionally this makes it very easy to define all the limits in one line in the Main program.

### Search class

- The search abstract class was recommended to us by AI as we were asking it questions and we really liked the design decision.
- This abstract class defines the blueprint for all Search methods (BFS, DLS, and BackTreeBFS), it defines the things that each search algorithm needs regardless of implementation.
- First the class initializes the cost function passed into the algorithm since we made cost functions modular.
- Second the class has a children() method that is used by all search algorithms to determine the children of a SearchNode that they need to search through.
  - This works by taking in the SearchNode passed to the function and looping through all defined moves and applying them to the cube and returning a list of the new nodes.
  - One design decision was to skip consecutive moves on the same face because they can be replaced by one move (ex: R R = R2)
  - This brings the total children down to 15 moves instead of 18 and helps the ability to find the shortest solution

### Front BFS

- FrontBFS extends the Search abstract class
- It is designed to take in the SearchConfig and CostFunction when constructed and use the abstract class method to initialize the cost function and assign limitBFS to the object from the search config.
- The core search algorithm is just a simple BFS implementation using a Queue data structure.
- The algorithm searches nodes for a cube state that has a cost of 0 meaning a solved cube and returns if found
- If the depth limit (limitBFS) is reached we defined a list of search nodes called depthLimitNodes which stores all the SearchNodes at the limitBFS depth and is passed to the DLS algorithm
- Additionally, we designed the algorithm to return a Result object that we defined ourselves which stores a list of moves to the solution (solved cube) or null if there was no solution found and the depthLimitNodes to pass onto DLS
- Result(solution moves, depthLimitNodes)

### Back Tree (BFS)

- Extends the Search abstract class
- takes in the limitHash value and the cost function passed in
- The BackTree object holds a HashMap with a list of SearchNodes mapped to keys (cost values) as defined by the paper.
- This represents cube configurations (SearchNodes) that are rechable from the solved cube state with a depth of limitHash.
- The main algorithm is in the build function which uses BFS (same approach as FrontBFS) to build the HashMap.
- While within the bounds of the limitHash depth the algorithm calculates the cost of each SearchNode and adds the node to the appropriate list keyed by the cost.
- The find() method takes in a cube state and determines if it is present in the BackTree HashMap and returns the cube node if that is true.

### Depth Limited Search (DLS)

- Extends the Search abstract class
- Takes in limitDFS, a cost function (required by Search abstract class), and a BackTree
- Also designed to have a boolean flag called checkEveryDepth which will determine if DLS checks the BackTree at every depth or just the bottom Node
  - This was decided to allow the algorithm to potentially find solutions earlier with the trade-off of additional BackTree lookups, since the paper just has DLS look at the bottom node.
- The core DLS algorithm follows a traditional recursive DFS approach up to limitDFS.
  - The algorithm searches with DFS for a SearchNode that has a match in the BackTree
  - If a match is found the solution is returned by combining the path from scrambled -> current node and current node -> solved from the BackTree

### Solver and Main

- The Solver class takes in the SearchConfig and a CostFunction and creates the BFS, BackTree, and DLS objects.
- The Solver also defines the solve methods which perform the BFS and DLS algorithms appropriately and retuns the solution which is a list of Moves
- Main.java handles scrambling the cube, defining the SearchConfigs (limits) and initializing the solver.
- Main also initializes the renderer which outputs the cube to the terminal and any print statements.

# Experiments & Updates
