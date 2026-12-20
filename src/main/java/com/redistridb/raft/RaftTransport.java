package com.redistridb.raft;
import java.io.IOException;

public interface RaftTransport {
    RequestVoteResponse requestVote(
            int targetNodeId,
            RequestVoteRequest request
    ) throws IOException;
}