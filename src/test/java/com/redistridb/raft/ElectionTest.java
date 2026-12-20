package com.redistridb.raft;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LeaderElectionTest {

    @Test
    void candidateWinsWithMajority() {

        RaftNode n1 = new RaftNode(1);
        RaftNode n2 = new RaftNode(2);
        RaftNode n3 = new RaftNode(3);

        RaftCluster cluster = new RaftCluster(
                List.of(n1, n2, n3), null);

        boolean result = cluster.startElection(2);

        assertTrue(result);
        assertEquals(RaftNode.State.LEADER, n2.getState());
        assertEquals(1, n2.getCurrentTerm());
    }

    @Test
    void candidateLosesWithoutMajority() {

        RaftNode n1 = new RaftNode(1);
        RaftNode n2 = new RaftNode(2);
        RaftNode n3 = new RaftNode(3);

        n1.requestVote(new RequestVoteRequest(1, 1));
        n3.requestVote(new RequestVoteRequest(1, 1));

        RaftCluster cluster = new RaftCluster(
                List.of(n1, n2, n3), null);

        boolean result = cluster.startElection(2);

        assertFalse(result);

        assertEquals(
                RaftNode.State.CANDIDATE,
                n2.getState());

        assertEquals(1, n2.getCurrentTerm());
    }

    @Test
    void nodeCannotVoteTwiceInSameTerm() {

        RaftNode node = new RaftNode(1);

        RequestVoteResponse first = node.requestVote(new RequestVoteRequest(1, 2));

        RequestVoteResponse second = node.requestVote(new RequestVoteRequest(1, 3));

        assertTrue(first.isVoteGranted());
        assertFalse(second.isVoteGranted());
        assertEquals(2, node.getVotedFor());
    }

    @Test
    void nodeStepsDownOnHigherTerm() {

        RaftNode node = new RaftNode(1);

        node.startElection();

        node.observeHigherTerm(5);

        assertEquals(5, node.getCurrentTerm());
        assertEquals(
                RaftNode.State.FOLLOWER,
                node.getState());
        assertNull(node.getVotedFor());
    }
}
