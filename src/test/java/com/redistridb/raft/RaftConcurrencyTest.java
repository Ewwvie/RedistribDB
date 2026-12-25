package com.redistridb.raft;

import org.junit.jupiter.api.Test;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class RaftConcurrencyTest {

    @Test
    void nodeCannotGrantTwoVotesInSameTerm() throws Exception {

        RaftNode node = new RaftNode(3);

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch start = new CountDownLatch(1);

        try {
            Future<RequestVoteResponse> first =
                    executor.submit(() -> {
                        start.await();
                        return node.requestVote(
                                new RequestVoteRequest(1, 1)
                        );
                    });

            Future<RequestVoteResponse> second =
                    executor.submit(() -> {
                        start.await();
                        return node.requestVote(
                                new RequestVoteRequest(1, 2)
                        );
                    });

            start.countDown();

            RequestVoteResponse response1 = first.get();
            RequestVoteResponse response2 = second.get();

            int grantedVotes =
                    (response1.isVoteGranted() ? 1 : 0)
                    + (response2.isVoteGranted() ? 1 : 0);

            assertEquals(1, grantedVotes);

            assertNotNull(node.getVotedFor());

            assertTrue(
                    node.getVotedFor() == 1 ||
                    node.getVotedFor() == 2
            );

        } finally {
            executor.shutdownNow();
        }
    }
}