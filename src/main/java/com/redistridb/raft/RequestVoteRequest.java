package com.redistridb.raft;

public class RequestVoteRequest {

    private final int term;
    private final int candidateId;

    public RequestVoteRequest(int term, int candidateId) {
        this.term = term;
        this.candidateId = candidateId;
    }

    public int getTerm() {
        return term;
    }

    public int getCandidateId() {
        return candidateId;
    }
}