
package com.redistridb.raft;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server implements AutoCloseable {

    private final RaftNode node;
    private final int port;

    private ServerSocket serverSocket;
    private volatile boolean running;

    private final ExecutorService executor =
            Executors.newFixedThreadPool(10);

    public Server(RaftNode node, int port) {
        this.node = node;
        this.port = port;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;

        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                executor.submit(() -> handleRequest(clientSocket));

            } catch (IOException e) {
                if (running) {
                    throw e;
                }
            }
        }
    }

    private void handleRequest(Socket socket) {

        try (
            socket;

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

            String message = reader.readLine();

            if (message == null) {
                return;
            }

            RequestVoteRequest request =
                    Protocol.decodeRequest(message);

            RequestVoteResponse response =
                    node.requestVote(request);

            writer.write(Protocol.encodeResponse(response));
            writer.newLine();
            writer.flush();

        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Failed to handle TCP request: " + e.getMessage());
        }
    }

    @Override
    public void close() throws IOException {
        running = false;

        if (serverSocket != null) {
            serverSocket.close();
        }

        executor.shutdownNow();
    }
}
