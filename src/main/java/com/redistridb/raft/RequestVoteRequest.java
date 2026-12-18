package com.redistridb.raft;

public class RequestVoteRequest {

    private final long term;
    private final int candidateId;

    public RequestVoteRequest(long term, int candidateId) {
        this.term = term;
        this.candidateId = candidateId;
    }

    public long getTerm() {
        return term;
    }

    public int getCandidateId() {
        return candidateId;
    }
}