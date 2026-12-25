package com.redistridb.raft;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TCPRaftTransportTest {

    @Test
    void sendsRequestVoteOverTcp() throws Exception {

        RaftNode node = new RaftNode(2);

        int port;

        try (ServerSocket temporarySocket = new ServerSocket(0)) {
            port = temporarySocket.getLocalPort();
        }

        Server server = new Server(node, port);

        Thread serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (IOException e) {
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
            }
        });

        serverThread.setDaemon(true);
        serverThread.start();

        try {
            TCPRaftTransport transport = new TCPRaftTransport(
                    Map.of(2, "localhost:" + port)
            );

            RequestVoteResponse response = null;

            long deadline = System.currentTimeMillis() + 3000;

            while (response == null &&
                    System.currentTimeMillis() < deadline) {
                try {
                    response = transport.requestVote(
                            2,
                            new RequestVoteRequest(1, 1)
                    );
                } catch (IOException e) {
                    Thread.sleep(20);
                }
            }

            assertNotNull(response, "TCP server did not respond");
            assertEquals(1, response.getTerm());
            assertTrue(response.isVoteGranted());

            assertEquals(1, node.getVotedFor());

        } finally {
            server.close();
        }
    }
}