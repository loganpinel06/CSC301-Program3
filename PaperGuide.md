# Paper Guide: *Solving Rubik's Cube Using Graph Theory*

> AI-generated reference notes (Claude, 2026-12-01) to help interpret the paper for CSC-301 Program 3. Cite this in the AI logs.

## What the paper is about

**The problem:** solving a cube means finding a path through a huge graph. Each cube state is a node, and each of the 18 moves is an edge. There are about 43 quintillion states, but every one is at most 20 moves from solved ("God's number").

**The tools it combines**, each with a different strength and weakness:

| Technique | Strength | Weakness |
|---|---|---|
| **BFS** | Finds the shortest path | Memory grows about 15× per level |
| **DLS** (depth-limited DFS) | Uses almost no memory | Slow, and doesn't find the shortest path |
| **Bidirectional search** | Searching from both ends and meeting in the middle covers twice the depth | You have to store one side and check for matches |

**The paper's idea:** use each technique where it's strongest.
1. **BFS from the scrambled cube** for the first few levels.
2. **Switch to DLS** to go deeper without running out of memory.
3. **Meet a tree grown backward from the solved cube.**
4. **Use a "cost" number** to speed up checking whether a front node matches a back node.

The math proof section (section 4) only shows that BFS finds shortest paths. The results section is about parallel speedup, which the README says isn't required. Most of the useful content is in **sections 3.2–3.4, 5.1 and 5.2**.

## How the whole algorithm fits together

```
FRONT (from scramble)                                BACK (from solved)

scrambled ──BFS──► level limitBFS ──DLS──► depth  ⇄  back tree to limitHash
   │                (frontier)       limitBFS+limitDFS   stored in HashMap
   │                                       │             cost → [cubes]
   └─ any node with cost 0? → solved       └─ look up node's cost, then compare
                                              full cube with each cube in that bucket

match found → solution = front path + (back path reversed, each move inverted)
```

**How far it can reach:** about `limitBFS + limitDFS + limitHash` moves.
- **The paper's example:** 5 + a few + 5.
- **Key point:** the back tree is the *same for every scramble*, so it can be built **once** and reused across thousands of benchmark solves.

## What Table 1 tells us

A test script reproduced the paper's Table 1 exactly. At level 3 it gets 4,339 nodes, with cost-0/12/16/24 counts of 1/72/144/546. At level 4 it gets 65,089 nodes, with cost-0 = 55 and cost-40 = 1,776. Two conclusions:

**1. The paper's cost is the simple one.** It's the number of stickers whose color doesn't match their face's center color, so it ranges from 0 to 48. A single turn from solved gives a cost of exactly 12, which is why every depth-1 cube lands in the cost-12 bucket.

**2. The paper never removed duplicate states.** Its node counts are just 18 × 15ⁿ, with no check for cubes it had already seen. That's also why 55 nodes have cost 0 at level 4: sequences like `U D U' D'` lead right back to solved. Removing duplicates (only 44,149 distinct cubes at depth 4 vs. 60,750 generated) is a **legitimate design choice and a good diary experiment**.

## The four rubric parts

**These are questions, not answers.** For each part: what the paper says and what it leaves out. The decisions are mine to make.

### 1. BFS from the scrambled cube (10 pts)

- **What the paper says:** expand level by level up to `limitBFS`. Compute each new node's cost, and if it's 0 you're done. The nodes at the last level become the starting points for DLS.
- **What's missing, and what to decide:**
  - **What a search node holds.** It needs at least a cube, a way to rebuild its path (a parent link plus the move that produced it?), and its depth. Does it store its cost, or recompute it?
  - **Pruning:** at least the same-face rule (`sameFace`). Also remove duplicate states with a visited set? That costs memory but means fewer nodes.
  - **What `limitBFS` should be.** Depth 5 means about 900k nodes in memory. Measure it.
  - **An optional improvement:** the paper only checks for cost 0 during BFS. Each BFS node could also be looked up in the back tree, which finds solutions up to `limitBFS + limitHash` moves before DLS even starts. Needs justifying in the diary, since it goes beyond the paper.

### 2. Scrambled cube cost calculation (10 pts)

- **What the paper says:** "misplaced facelets", and nothing more.
- **What Table 1 confirms:** the definition is the number of stickers that don't match their face's center color.
- **What to decide:**
  - **Implementation and speed.** It runs on every node, millions of times, so it needs to be fast.
  - **How to make it swappable.** Use a `CostFunction` interface so a second definition can be compared in the diary.
  - **Something to understand and write about:** cost **isn't a distance**. Two different cubes can have the same cost; level 4 has 55 nodes with cost 0 even though only one of them is the solved state. That's why matching must always finish with a full-state comparison.

### 3. DLS using the cost (10 pts)

- **What the paper says:** from each frontier node, run DFS down to `limitDFS`. At the bottom level, use each node's cost as the HashMap key and compare against every cube in that bucket.
- **What's missing, and what to decide:**
  - **Recursion or an explicit stack?** Recursion is simpler. A stack avoids Java's per-call overhead.
  - **Check only at the bottom level, as the paper does, or at every depth?** Checking only at the bottom can **miss shorter solutions** in between. Checking at every depth costs more lookups. One of the best diary experiments.
  - **Does `limitDFS` count from the DLS root or from the scrambled cube?** Pick one and say so.
  - **The interesting one:** is the cost only a lookup key, or can it also cut off branches? Hint: a single move changes at most 20 stickers. What does that mean for how many more moves a node with cost *c* needs at minimum? Could that let a whole branch be skipped?
  - **Stopping:** what happens when a match is found deep inside the recursion?

### 4. The back tree (10 pts)

- **What the paper says:** BFS from the **solved** cube to `limitHash`, storing **all** levels 0 through `limitHash` in a `HashMap` keyed by cost. Each cost maps to a list of cubes.
- **What's missing, and what to decide:**
  - **What each entry stores.** The cube, plus the moves *from solved* to reach it. Applying those moves in reverse order, each inverted, gives the path *back* to solved, which is the second half of the solution.
  - **Build it once and reuse it.** The paper builds it alongside every solve; reuse across solves is a big win for the benchmark.
  - **Removing duplicates** here too.
  - **Memory and `limitHash`.** Depth 5 is about 976k entries without removing duplicates.
  - **A diary point:** Table 1 shows the cost buckets get big, nearly 89k cubes for cost 37 at level 5. So the cost key only narrows the search a little. Keying the map by the **full cube** instead (`HashMap<Cube, ...>`, using `Cube`'s `equals`/`hashCode`) makes a lookup instant. Since the rubric literally says "mapping costs to cubes", **build the paper's version**, then measure the full-cube version as an experiment.

## What *not* to take from the paper

- **Parallelism and the speedup formulas (section 6):** the README says they aren't needed.
- **Its numbers:** several are wrong (15² × 18 = 4,050, not 450; section 5.2 contradicts itself on level 5). Measure my own.
- **"Solves any cube within 20 moves":** with depth-5 limits, the algorithm only reaches about 10–15 moves. That's why the benchmark uses short scrambles.

## How the professor wants it used

The README says *"the broad structure should match the paper's, but the implementation details are up to you"*, and grades the diary on **experimentation and justification**. So:

- **The paper is the outline.** I need recognizable versions of all four pieces: front BFS, cost, DLS that uses cost, and a back tree keyed by cost.
- **Every gap above is a decision I'm expected to make and defend.** The gaps are deliberate; they're what the diary points are for.
- **Going beyond the paper is fine** (removing duplicates, building the back tree once, checking at every depth, pruning by cost), as long as the four pieces are still there and the diary explains why.

## Suggested order for the core

1. Cost function
2. Search node and path rebuilding
3. Back tree (test it alone: a 3-move scramble should match a back-tree entry directly)
4. Front BFS
5. DLS with matching
6. Benchmark and tuning the limits
