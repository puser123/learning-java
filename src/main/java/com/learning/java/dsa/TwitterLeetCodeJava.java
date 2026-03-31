package com.learning.java.dsa;


import java.util.*;
import java.util.stream.Collectors;

/**
 * Your Twitter object will be instantiated and called as such:
 * Twitter obj = new Twitter();
 * obj.postTweet(userId,tweetId);
 * List<Integer> param_2 = obj.getNewsFeed(userId);
 * obj.follow(followerId,followeeId);
 * obj.unfollow(followerId,followeeId);
 */
class Twitter {

    private Map<Integer, Deque<Integer>> userIdToNewsFeed;
    // Need to know who all are following me.
    private Map<Integer, Set<Integer>> followers;
    private Map<Integer, Integer> tweetIdToUserId;
    public Twitter() {
        this.userIdToNewsFeed = new HashMap<>();
        this.followers = new HashMap<>();
        this.tweetIdToUserId = new HashMap<>();
    }

    public void postTweet(int userId, int tweetId) {
        // Oncet this tweet is psoted by userID you have to pass it to all of its follower feed.
        Set<Integer> followers = this.followers.get(userId);
        this.tweetIdToUserId.put(tweetId, userId);
        if(followers != null  && !followers.isEmpty())
        followers.stream().forEach(followerId -> {
            this.userIdToNewsFeed.computeIfAbsent(followerId, id -> new LinkedList<>());
            if(this.userIdToNewsFeed.get(followerId).size() >= 10) {
                this.userIdToNewsFeed.get(followerId).removeLast();
            }
            this.userIdToNewsFeed.get(followerId).addFirst(tweetId);
        });
    }

    public List<Integer> getNewsFeed(int userId) {
        return userIdToNewsFeed.get(userId).stream().collect(Collectors.toList());
    }

    public void follow(int followerId, int followeeId) {
        this.followers.computeIfAbsent(followeeId , id -> new HashSet<>());
        this.followers.get(followeeId).add(followerId);
    }

    public void unfollow(int followerId, int followeeId) {
        this.followers.get(followeeId).remove(followerId);
        // remove all the items which are present follwerId timeline
        if(this.userIdToNewsFeed.containsKey(followerId)) {
            this.userIdToNewsFeed.get(followerId)
                    .removeIf(item -> {
                        return this.tweetIdToUserId.containsKey(item) && this.tweetIdToUserId.get(item) == followeeId;
                    });
        }
    }
}


public class TwitterLeetCodeJava {
}
