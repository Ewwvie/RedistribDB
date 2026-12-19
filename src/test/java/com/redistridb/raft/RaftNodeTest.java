package com.redistridb.raft;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RaftNodeTest {
    @Test
    void newNodeShouldStartAsFollower() {
        RaftNode node = new RaftNode(1);

        assertEquals(RaftNode.State.FOLLOWER, node.getState());
    }

    @Test
    void newNodeShouldStartAtTermZero() {
        RaftNode node = new RaftNode(1);

        assertEquals(0, node.getCurrentTerm());
    }

    @Test
    void newNodeShouldHaveNoVoteInitially() {
        RaftNode node = new RaftNode(1);

        assertNull(node.getVotedFor());
    }

    @Test
    void nodeShouldHaveCorrectId() {
        RaftNode node = new RaftNode(3);

        assertEquals(3, node.getNodeId());
    }

    @Test
    void nodeShouldRejectOldTerm() {
        RaftNode node = new RaftNode(1);

        node.requestVote(new RequestVoteRequest(5, 2));

        RequestVoteResponse response = node.requestVote(new RequestVoteRequest(4, 3));

        assertFalse(response.isVoteGranted());
        assertEquals(5, response.getTerm());
    }

    @Test
    void nodeShouldResetVoteOnHigherTerm() {
        RaftNode node = new RaftNode(1);

        node.requestVote(new RequestVoteRequest(1, 2));

        RequestVoteResponse response = node.requestVote(new RequestVoteRequest(2, 3));

        assertTrue(response.isVoteGranted());
        assertEquals(2, node.getCurrentTerm());
        assertEquals(3, node.getVotedFor());
    }
// as from the vid, 1. Node 1 starts an election in term 1 and is a cand, vote from 2 in term 5 , term to be updated to 5 and step down and clr vote
    @Test
    void nodeShouldStepDownWhenReceivingHigherTermVoteRequest() {
        RaftNode node = new RaftNode(1);

        node.startElection();

        assertEquals(RaftNode.State.CANDIDATE, node.getState());

        RequestVoteResponse response = node.requestVote(new RequestVoteRequest(5, 2));

        assertTrue(response.isVoteGranted());
        assertEquals(5, node.getCurrentTerm());
        assertEquals(RaftNode.State.FOLLOWER, node.getState());
        assertEquals(2, node.getVotedFor());
    }
}