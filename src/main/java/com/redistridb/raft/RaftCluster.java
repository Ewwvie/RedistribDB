package com.redistridb.raft;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RaftCluster {
    private final List<RaftNode> nodes;
    private final RaftTransport transport;

    public RaftCluster(List<RaftNode> nodes, RaftTransport transport) {

        if (nodes == null || nodes.isEmpty()) {
            throw new IllegalArgumentException("Not enough nodes");
        }

        this.nodes = new ArrayList<>(nodes);

        if (transport == null) {

            MemoryTransport memoryTransport = new MemoryTransport();

            for (RaftNode node : this.nodes) {
                memoryTransport.registerNode(node);
            }

            this.transport = memoryTransport;

        } else {
            this.transport = transport;
        }
    }

    public boolean startElection(int candidateId) {

        RaftNode candidate = getNode(candidateId);

        candidate.startElection();

        int votesReceived = 1;

        for (RaftNode node : nodes) {

            if (node.getNodeId() == candidateId) {
                continue;
            }

            RequestVoteRequest request = new RequestVoteRequest(
                    candidate.getCurrentTerm(),
                    candidateId);

            try {
                RequestVoteResponse response = transport.requestVote(node.getNodeId(), request);

                if (response.getTerm() > candidate.getCurrentTerm()) {
                    candidate.observeHigherTerm(response.getTerm());
                    return false;
                }

                if (response.isVoteGranted()) {
                    votesReceived++;
                }

            } catch (IOException e) {
                continue;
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
                "Didn't find node " + nodeId);
    }
}
