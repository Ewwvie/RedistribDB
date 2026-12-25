package com.redistridb.raft;

public class Protocol {

    public static String encodeRequest(RequestVoteRequest request) {
        return "REQUEST_VOTE "
                + request.getTerm() + " "
                + request.getCandidateId();
    }

    public static RequestVoteRequest decodeRequest(String message) {

        String[] parts = message.trim().split("\\s+");

        if (parts.length != 3 || !parts[0].equals("REQUEST_VOTE")) {
            throw new IllegalArgumentException("Invalid vote request");
        }

        long term = Long.parseLong(parts[1]);
        int candidateId = Integer.parseInt(parts[2]);

        return new RequestVoteRequest(term, candidateId);
    }

    public static String encodeResponse(RequestVoteResponse response) {

        return response.getTerm() + " "
                + response.isVoteGranted();
    }

    public static RequestVoteResponse decodeResponse(String message) {

        String[] parts = message.trim().split("\\s+");

        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid vote response");
        }

        long term = Long.parseLong(parts[0]);
        boolean voteGranted;

        if (parts[1].equals("true")) {
            voteGranted = true;
        } else if (parts[1].equals("false")) {
            voteGranted = false;
        } else {
            throw new IllegalArgumentException("Invalid vote status");
        }

        return new RequestVoteResponse(term, voteGranted);
    }
}