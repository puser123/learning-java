package com.learning.java.dsa.atlassian;

import java.util.*;

/**
 *
 *  List<String> getResults(List<Ballot> ballots)
 * Ballot - ""
 * - you don't have to vote all the three preson
 * 1st - ballot - "abc" , a -> 3 votes, b -> 2 votes, c -> 1 vote
 * 2nd ballot - "acd" , a -> 3 votes.
 *
 * Output expected
 * a,b,c,d
 * - descending order of teams based on vote
 *
 * Input size
 * - ~ 100 ballots
 *
 * "abc", "cde", "efz", "ed", "da"
 * - a -> 3 + 2 = 5
 *  - b ->  2
 *  - c -> 1 + 3 =4
 *  - d -> 2 + 2 + 3 = 7
 *  - e -> 1 + 3 + 3 = 7
 *  - f -> 2
 *  - z -> 1
 *
 *  need to find out how many unique team there
 *  - vote count per team.
 *  - map < team, voteCount> -
 *   - list, apply sorting based on vote count.
 * - Most first place vote.
 *
 *  d, e, a, c, f, b, z
 */
class Vote {
    private String teamName;
    private Integer vote;

    Vote(String teamName, Integer vote) {
        this.teamName = teamName;
        this.vote = vote;
    }
    public String getTeamName() {
        return teamName;
    }

    public Integer getVote() {
        return vote;
    }
}
class Ballot {
    private List<Vote> votes;

    Ballot(List<Vote> votes){
        this.votes = votes;
    }
    public List<Vote> getVotes() {
        return votes;
    }
}


class TupleThree<T1,T2, T3> {
    T1 t1; // team name
    T2 t2; // vote count
    T3 t3; // Earliest vote;

    TupleThree(T1 t1, T2 t2, T3 t3){
        this.t1 = t1;
        this.t2 = t2;
        this.t3 = t3;
    }

    public T1 getT1() {
        return t1;
    }

    public T2 getT2() {
        return t2;
    }

    public T3 getT3() {
        return t3;
    }
}

interface WinnerStrategy extends Comparator<TupleThree<String, Integer, Integer>>{

}
class SimpleWinnerStrategy implements WinnerStrategy {

    @Override
    public int compare(TupleThree<String, Integer, Integer> o1, TupleThree<String, Integer, Integer> o2) {
        return o2.getT2() - o1.getT2();
    }
}
class EarlyVoterWinnerStrategy implements WinnerStrategy {

    @Override
    public int compare(TupleThree<String, Integer, Integer> o1, TupleThree<String, Integer, Integer> o2) {
        if( o2.getT2() - o1.getT2() == 0) {
            return o1.getT3() - o2.getT3();
        } return  o2.getT2() - o1.getT2();
    }
}
class BallotVotingApp {

    private Map<String, TupleThree<String, Integer, Integer>> teamToVoteCount;
    private WinnerStrategy winnerStrategy;
    BallotVotingApp(WinnerStrategy winnerStrategy) {
        this.winnerStrategy = winnerStrategy;
        this.teamToVoteCount = new HashMap<>();
    }

    List<String> getResults(List<Ballot> ballots) {
        ballots.stream().forEach(ballot -> {
            List<Vote> votes = ballot.getVotes();
            for(int i=0;i<votes.size();i++) {
                final Integer index = i;
                final Vote vote = votes.get(i);
                teamToVoteCount.computeIfAbsent(votes.get(i).getTeamName(), x -> new TupleThree<>(vote.getTeamName(),
                        0 , index));
                TupleThree<String, Integer, Integer> tuple = teamToVoteCount.get(votes.get(i).getTeamName());
                teamToVoteCount.put(tuple.getT1(), new TupleThree<>(tuple.getT1(), tuple.getT2() + votes.get(i).getVote(),
                        tuple.getT3() > i ? i: tuple.getT3()));
            }
        });
        // Do the sorting of teamToVoteCount based on vote count.
        List<TupleThree<String, Integer, Integer>> teams = new ArrayList<>();
        teamToVoteCount.entrySet()
                .stream().forEach(stringIntegerEntry -> {
                    System.out.println(stringIntegerEntry.getKey() + " " + stringIntegerEntry.getValue().getT2()  +" " + stringIntegerEntry.getValue().getT3());
                    teams.add(stringIntegerEntry.getValue());
                });

        teams.sort(winnerStrategy);

        List<String> results = new ArrayList<>();
        for(int i=0;i<teams.size();i++) {
            results.add(teams.get(i).getT1());
        }
        return results;
    }
}

public class BallotVoting {
    public static void main(String[] args) {
        /**
         * "abc"
         * "def"
         * "def"
         * d - 3 + 3 = 6
         * e -> 2 + 2 = 4
         * a -> 3
         * b -> 2
         *
         * b -  2nd vote - 1st.
         * f - 3rd vote - 2
         *
         * f- > 1 + 1 =2
         * c -> 1
         *
         *
         * "afc"
         * "deb"
         * "deb"
         *
         * [d, e, a, f, b, c]
         *
         * "abc"
         * "abf"
         * "dbm"
         * a, b, d, c, f,m,
         *
         */

        Ballot b1 = new Ballot(Arrays.asList(new Vote("a", 3), new Vote("b",2)
                , new Vote("c", 1)));

        Ballot b2= new Ballot(Arrays.asList(new Vote("a", 3), new Vote("b",2),
                new Vote("f",1)));

        Ballot b3= new Ballot(Arrays.asList(new Vote("d", 3), new Vote("b",2),
                new Vote("m",1)));

        // [d, e, a, b, f, c]
        //

//        WinnerStrategy winnerStrategy = new SimpleWinnerStrategy();
//        BallotVoting ballotVoting = new BallotVoting(winnerStrategy);
//        List<String> results = ballotVoting.getResults(Arrays.asList(b1,b2,b3));
//        System.out.println(results);

        WinnerStrategy firstVoterStrategy = new EarlyVoterWinnerStrategy();
        BallotVotingApp earlyVoterBallotVoting = new BallotVotingApp(firstVoterStrategy);

        List<String> results2 = earlyVoterBallotVoting.getResults(Arrays.asList(b1,b2,b3));
        System.out.println(results2);

    }
}