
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

    public RequestVoteResponse requestVote(RequestVoteRequest request) {

    if (request.getTerm() < currentTerm) {
        return new RequestVoteResponse(currentTerm, false);
    }
    if (request.getTerm() > currentTerm) {
        currentTerm = request.getTerm();
        votedFor = null;
        state = State.FOLLOWER;
    }

    if (votedFor == null || votedFor == request.getCandidateId()) {
        votedFor = request.getCandidateId();
        return new RequestVoteResponse(currentTerm, true);
    }
    return new RequestVoteResponse(currentTerm, false);
}
}
