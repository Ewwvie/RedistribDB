package com.redistridb.raft;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class TCPRaftTransport implements RaftTransport {

    private final Map<Integer, String> nodeAddresses;

    public TCPRaftTransport(Map<Integer, String> nodeAddresses) {
        this.nodeAddresses = Map.copyOf(nodeAddresses);
    }

    @Override
    public RequestVoteResponse requestVote(
            int targetNodeId,
            RequestVoteRequest request
    ) throws IOException {

        String address = nodeAddresses.get(targetNodeId);

        if (address == null) {
            throw new IOException("Unknown node: " + targetNodeId);
        }

        String[] parts = address.split(":");

        if (parts.length != 2) {
            throw new IOException("Invalid node address: " + address);
        }

        String host = parts[0];
        int port;

        try {
            port = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new IOException("Invalid port: " + address, e);
        }

        try (
            Socket socket = new Socket(host, port);

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                    socket.getInputStream(),
                    StandardCharsets.UTF_8
                )
            );

            BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                    socket.getOutputStream(),
                    StandardCharsets.UTF_8
                )
            )
        ) {

            socket.setSoTimeout(3000);

            writer.write(Protocol.encodeRequest(request));
            writer.newLine();
            writer.flush();

            String response = reader.readLine();

            if (response == null) {
                throw new IOException("Node closed connection without response");
            }

            try {
                return Protocol.decodeResponse(response);
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid response from node", e);
            }
        }
    }
}