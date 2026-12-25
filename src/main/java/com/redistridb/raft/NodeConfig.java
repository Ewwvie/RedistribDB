
package com.redistridb.raft;

import java.util.Map;

public record NodeConfig(
        int nodeId,
        int port,
        Map<Integer, String> peers,
        String dataDirectory
) {
    public NodeConfig {
        if (nodeId < 1) {
            throw new IllegalArgumentException("Invalid node ID");
        }

        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Invalid port");
        }

        if (peers == null || peers.containsKey(nodeId)) {
            throw new IllegalArgumentException("Invalid peer configuration");
        }

        peers = Map.copyOf(peers);

        if (dataDirectory == null || dataDirectory.isBlank()) {
            throw new IllegalArgumentException("Data directory required");
        }
    }
}
