//Logan

//stores the parameters defined by the research paper
//limitBFS
//limitDFS
//limitHash

public final class SearchConfig {
    //define limitBFS, limitDFS, and limitHash
    //as private final vairables
    private final int limitBFS;
    private final int limitDFS;
    private final int limitHash;

    //constructor
    public SearchConfig(int limitBFS, int limitDFS, int limitHash) {
        this.limitBFS = limitBFS;
        this.limitDFS = limitDFS;
        this.limitHash = limitHash;
    }

    //getters
    public int limitBFS() {
        return limitBFS;
    }
    
    public int limitDFS() {
        return limitDFS;
    }

    public int limitHash() {
        return limitHash;
    }

    //toString override
    @Override
    public String toString() {
        return "BFS=" + limitBFS + " DFS=" + limitDFS + " Hash=" + limitHash;
    }
}
