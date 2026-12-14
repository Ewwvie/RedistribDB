
package com.redistridb.raft;

public class RaftNode {
    public enum State {
        FOLLOWER,
        CANDIDATE,
        LEADER
    }
    private final int nodeId;
    private State state;
    private long currentTerm;
    private Integer votedFor;

    public RaftNode(int nodeId) {
        this.nodeId = nodeId;
        this.state = State.FOLLOWER;
        this.currentTerm = 0;
        this.votedFor = null;
    }

    public int getNodeId() {
        return nodeId;
    }

    public State getState() {
        return state;
    }

    public long getCurrentTerm() {
        return currentTerm;
    }

    public Integer getVotedFor() {
        return votedFor;
    }
}
