/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SocialNetwork provides methods that operate on a social network.
 */
public class SocialNetwork {

    /**
     * Guess who might follow whom, from evidence found in tweets.
     * 
     * @param tweets a list of tweets providing the evidence, not modified by this method.
     * @return a social network (as defined above) in which user A follows user B
     *         if and only if there is evidence for it in the given list of tweets.
     *         One kind of evidence that A follows B is if A @-mentions B in a tweet.
     *         All usernames in the returned social network must be either authors
     *         or @-mentions in the list of tweets.
     */
    public static Map<String, Set<String>> guessFollowsGraph(List<Tweet> tweets) {
        Map<String, Set<String>> followsGraph = new HashMap<>();

        Pattern mentionPattern = Pattern.compile("(?<=@)\\w+");

        for (Tweet tweet : tweets) {
            String author = tweet.getAuthor().toLowerCase();
            String text = tweet.getText();

            // Find all mentioned usernames
            Matcher matcher = mentionPattern.matcher(text);
            Set<String> mentions = new HashSet<>();

            while (matcher.find()) {
                String mentionedUser = matcher.group().toLowerCase();
                // User cannot follow themselves
                if (!mentionedUser.equals(author)) {
                    mentions.add(mentionedUser);
                }
            }

            if (!mentions.isEmpty()) {
                // Add mentions to the author's following set
                followsGraph.putIfAbsent(author, new HashSet<>());
                followsGraph.get(author).addAll(mentions);
            } else {
                // Ensure author still appears in map
                followsGraph.putIfAbsent(author, new HashSet<>());
            }
        }

        return followsGraph;
    }

    /**
     * Find the people in a social network who have the greatest influence, in
     * the sense that they have the most followers.
     * 
     * @param followsGraph a social network (as defined above)
     * @return a list of all distinct Twitter usernames in followsGraph, in
     *         descending order of follower count.
     */
    public static List<String> influencers(Map<String, Set<String>> followsGraph) {
        Map<String, Integer> followerCounts = new HashMap<>();

        // Step 1: Count followers for each user
        for (Map.Entry<String, Set<String>> entry : followsGraph.entrySet()) {
            String follower = entry.getKey().toLowerCase();

            // Ensure follower appears in the count map
            followerCounts.putIfAbsent(follower, 0);

            for (String followed : entry.getValue()) {
                String user = followed.toLowerCase();
                followerCounts.put(user, followerCounts.getOrDefault(user, 0) + 1);
            }
        }

        // Step 2: Sort users by follower count (descending)
        List<String> sortedUsers = new ArrayList<>(followerCounts.keySet());
        sortedUsers.sort((u1, u2) -> {
            int cmp = followerCounts.get(u2).compareTo(followerCounts.get(u1));
            if (cmp == 0) return u1.compareTo(u2); // break ties alphabetically
            return cmp;
        });

        return sortedUsers;
    }


}
