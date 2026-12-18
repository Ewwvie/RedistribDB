package com.redistridb.raft;

import java.util.ArrayList;
import java.util.List;

public class RaftCluster {
     private final List<RaftNode> nodes;

    public RaftCluster(List<RaftNode> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            throw new IllegalArgumentException(
                "Not enough"
            );
        }

        this.nodes = new ArrayList<>(nodes);
    }

    public boolean startElection(int candidateId) {

        RaftNode candidate = getNode(candidateId);

        candidate.startElection();

        int votesReceived = 1;

        for (RaftNode node : nodes) {

            if (node.getNodeId() == candidateId) {
                continue;
            }

            RequestVoteRequest request =
                new RequestVoteRequest(
                    candidate.getCurrentTerm(),
                    candidateId
                );

            RequestVoteResponse response =
                node.requestVote(request);

            if (response.getTerm() > candidate.getCurrentTerm()) {
                candidate.observeHigherTerm(response.getTerm());
                return false;
            }

            if (response.isVoteGranted()) {
                votesReceived++;
            }
        }

        int majority = (nodes.size() / 2) + 1;

        if (votesReceived >= majority) {
            candidate.becomeLeader();
            return true;
        }

        return false;
    }

    private RaftNode getNode(int nodeId) {

        for (RaftNode node : nodes) {
            if (node.getNodeId() == nodeId) {
                return node;
            }
        }
        throw new IllegalArgumentException(
            "didnt find " + nodeId
        );
    }
    
}
