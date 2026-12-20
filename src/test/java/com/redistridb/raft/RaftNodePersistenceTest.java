package com.redistridb.raft;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class RaftNodePersistenceTest {

    @TempDir
    Path tempDir;

    @Test
    void nodeShouldRememberVoteAfterRestart() throws IOException {

        Path stateFile = tempDir.resolve("node1.properties");

        StoredState storage1 = new StoredState(stateFile);
        RaftNode node1 = new RaftNode(1, storage1);

        RequestVoteResponse firstVote =
                node1.requestVote(new RequestVoteRequest(1, 2));

        assertTrue(firstVote.isVoteGranted());

        StoredState storage2 = new StoredState(stateFile);
        RaftNode restartedNode = new RaftNode(1, storage2);

      
        assertEquals(1, restartedNode.getCurrentTerm());
        assertEquals(2, restartedNode.getVotedFor());

        RequestVoteResponse secondVote =
                restartedNode.requestVote(new RequestVoteRequest(1, 3));

        assertFalse(secondVote.isVoteGranted());
        assertEquals(2, restartedNode.getVotedFor());
    }
}