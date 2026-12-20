
package com.redistridb.raft;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class MemoryTransport implements RaftTransport {
    private final Map<Integer, RaftNode> nodes = new HashMap<>();
    public void registerNode(RaftNode node) {
        if (nodes.containsKey(node.getNodeId())) {
            throw new IllegalArgumentException(
                    "Node already registered: " + node.getNodeId()
            );
        }
        nodes.put(node.getNodeId(), node);
    }

    @Override
    public RequestVoteResponse requestVote(
            int targetNodeId,
            RequestVoteRequest request
    ) throws IOException {
        RaftNode targetNode = nodes.get(targetNodeId);

        if (targetNode == null) {
            throw new IOException(
                    "Node not found: " + targetNodeId
            );
        }
        return targetNode.requestVote(request);
    }
}
