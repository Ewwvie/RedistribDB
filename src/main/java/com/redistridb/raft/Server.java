
package com.redistridb.raft;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Server implements AutoCloseable {

    private final RaftNode node;
    private final int port;

    private ServerSocket serverSocket;
    private volatile boolean running;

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
                handleRequest(clientSocket);

            } catch (IOException e) {
                if (running) {
                    throw e;
                }
            }
        }
    }

    private void handleRequest(Socket socket) throws IOException {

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

            RequestVoteRequest request =
                    Protocol.decodeRequest(message);

            RequestVoteResponse response =
                    node.requestVote(request);

            writer.write(Protocol.encodeResponse(response));
            writer.newLine();
            writer.flush();
        }
    }

    @Override
    public void close() throws IOException {

        running = false;

        if (serverSocket != null) {
            serverSocket.close();
        }
    }
}
