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
}