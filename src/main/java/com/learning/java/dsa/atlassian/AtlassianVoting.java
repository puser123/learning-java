package com.learning.java.dsa.atlassian;

import lombok.Getter;
import lombok.Setter;

import java.util.*;


/**
 * https://leetcode.com/discuss/interview-question/5923584/Atlassian-or-Voting-application-interview-question
 *
 * Given a list of votes for the candidates
 * {c1, c2, c1, c2, c1, c2, c3 ,c4, c4}
 * we need to determine the winner based on the total number of votes for each candidate.
 *
 * Question:
 * In case of tie, what are all the different strategies we can follow?
 *
 * Since there is no any other input we can try considerinh order
 * in case of tie, if a vote was given to first come first serve
 * or last come first serve.
 * or name b
 *
 * Which among the suggested strategy is the best ?
 * I googled and read that weighted strategy is a suitable one, but need help me with its implementation.
 *
 * c1 - 4
 * c2 - 4
 * c3 - 2
 * How would you break the tie.
 *
 */
interface WinnerSelectionStrategy extends Comparator<AtlassianSimpleVotingApp.Candidate> {

}

class DefaultVotingCountStrategy implements WinnerSelectionStrategy {
    @Override
    public int compare(AtlassianSimpleVotingApp.Candidate o1, AtlassianSimpleVotingApp.Candidate o2) {
        return Integer.compare(o2.getVoteCount(), o1.getVoteCount());
    }
}

class EarliestAppearanceStrategy implements WinnerSelectionStrategy {
    @Override
    public int compare(AtlassianSimpleVotingApp.Candidate o1, AtlassianSimpleVotingApp.Candidate o2) {
        int value =  Integer.compare(o2.getVoteCount(), o1.getVoteCount());
        if(value == 0) {
            return Integer.compare(o1.getFirstAppearingIndex(), o2.getFirstAppearingIndex());
        }
        return value;
    }
}

class AtlassianSimpleVotingApp {
    // Have priority  queue on voteCount,
    private final PriorityQueue<Candidate> queue;
    private final Map<String, Candidate> candidateMap;

    AtlassianSimpleVotingApp(WinnerSelectionStrategy winnerSelectionStrategy) {
        this.queue = new PriorityQueue<>(winnerSelectionStrategy);
        this.candidateMap = new HashMap<>();
    }

    public void processVotes(List<String> votes) {
        for(int i=0;i<votes.size();i++) {
            final int index = i;
            candidateMap.computeIfAbsent(votes.get(i), vote -> new Candidate(0, vote, index));
            Candidate candidate = candidateMap.get(votes.get(i));
            candidate.setVoteCount(candidate.getVoteCount() + 1);
        }
        candidateMap.entrySet().stream()
                .forEach(stringCandidateEntry -> {
                    queue.offer(stringCandidateEntry.getValue());
                });
    }

    public String getWinner() {
        return queue.peek().getName();
    }

    @Getter
    @Setter
    class Candidate {
        private int voteCount;
        private String name;
        private int firstAppearingIndex;
        Candidate(int voteCount, String name, int firstAppearingIndex) {
            this.voteCount = voteCount;
            this.name = name;
            this.firstAppearingIndex = firstAppearingIndex;
        }
    }
}

/**
 * https://leetcode.com/discuss/interview-question/6061641/Atlassian-Interview-DSA-round
 *
 *
 * Process a list of ballots, and return all candidates sorted in descending order by their
 * total number of points.
 * // List getResults(List ballots)
 * We pass in a list of ballots and we return a list of candidate names in descending order of the
 * total number of points that each candidate received.
 * Assume that we extract the candidates' names from the votes as we process them.
 * A voter is allowed to vote for up to three different candidates.
 * The order of the votes is important.
 * The first vote that a voter places is worth three points.
 * The second vote is worth two points.The third vote is worth one point.
 * The function should return a list of candidates in descending order of the total number of points received by the candidate.
 *
 *
 * Follow up
 * How to handle the scenario where the candidates have the same points? What strategies can be used.
 * He proposed 2 strategies and I was supposed to implement both of them based on the input.
 *
 * 1st Strategy -> supposed 2 candidates (A, B) have same points.
 * We have to declare the candidate as winner whoever reaches the winning point 1st.
 *
 * 2nd strategy -> votes placed in the ballot.
 * Whoever has the maximum votes in ballot at 0th index then 1st index and then last index.
 *
 */

public class AtlassianVoting {

    public static void main(String[] args) {
        Comparator<AtlassianSimpleVotingApp.Candidate> candidateComparator = (b,a) -> {
            if(a.getVoteCount() > b.getVoteCount()) {
                return 1;
            } else if(a.getVoteCount() < b.getVoteCount()) {
                return -1;
            } else {
                return b.getFirstAppearingIndex() - a.getFirstAppearingIndex();
            }
        };
        List<String> votes = Arrays.asList("c2" ,"c1", "c3", "c4", "c1", "c4","c2", "c4","c2", "c3","c1");
        /*
            We can use various strategy here to vary the algorithm.
         */
        WinnerSelectionStrategy votingCountStrategy = new EarliestAppearanceStrategy();
        AtlassianSimpleVotingApp votingApp = new AtlassianSimpleVotingApp(votingCountStrategy);
        votingApp.processVotes(votes);
        System.out.println("Winner : " + votingApp.getWinner());
    }

}
