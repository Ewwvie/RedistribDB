
package com.redistridb.raft;
import java.io.IOException;
import java.io.UncheckedIOException;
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
    private final StoredState storedState;

    public RaftNode(int nodeId) {
        this.nodeId = nodeId;
        this.state = State.FOLLOWER;
        this.currentTerm = 0;
        this.votedFor = null;
        this.storedState = null;
    }
    public RaftNode(int nodeId, StoredState storedState) throws IOException {
    
    this.nodeId = nodeId;
    this.storedState = storedState;
    if (storedState == null) {
    throw new IllegalArgumentException("StoredState cannot be null");
    }
    StoredState.PersistentState savedState = storedState.load();

    this.currentTerm = savedState.currentTerm();
    this.votedFor = savedState.votedFor();
    this.state = State.FOLLOWER;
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
            persistState(request.getTerm(), null);
        }

        if (votedFor == null || votedFor == request.getCandidateId()) {
            votedFor = request.getCandidateId();
             persistState(currentTerm, request.getCandidateId());
            return new RequestVoteResponse(currentTerm, true);
        }
        return new RequestVoteResponse(currentTerm, false);
    }

    public void startElection() {
      long newTerm = currentTerm + 1;
        persistState(newTerm, nodeId);
        currentTerm= newTerm;
        state = State.CANDIDATE;
        votedFor = nodeId;
    }

    public void becomeLeader() {
        if (state != State.CANDIDATE) {
            throw new IllegalStateException(
                    "Only a candidate can become leader");
        }

        state = State.LEADER;
    }

    public void observeHigherTerm(long newTerm) {
        if (newTerm > currentTerm) {
            currentTerm = newTerm;
            state = State.FOLLOWER;
            votedFor = null;
            persistState(newTerm, null);
        }
    }
    private void persistState(long term, Integer vote) {
    if (storedState == null) {
        return;
    }

    try {
        storedState.save(term, vote);
    } catch (IOException e) {
        throw new UncheckedIOException(
                "didnt persist",e 
        );
    }
}
}
