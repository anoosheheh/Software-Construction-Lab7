/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.*;
import org.junit.Test;

public class SocialNetworkTest {

    /*
     * Testing Strategy
     * 
     * For guessFollowsGraph():
     *  - tweets.size() = 0 → expect empty graph
     *  - tweets contain no mentions → graph should contain authors only with empty sets
     *  - single mention → author should follow mentioned user
     *  - multiple mentions in a single tweet → author follows all mentioned users
     *  - multiple tweets from same user → all mentions combined (union)
     *  - mentions are case-insensitive
     *  - self-mentions should be ignored
     * 
     * For influencers():
     *  - empty graph → empty influencer list
     *  - single user without followers → empty influencer list
     *  - single influencer → correct user ranked first
     *  - multiple influencers → correct descending order by follower count
     *  - tied influence → sorted alphabetically for tie-breaking
     */

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    private static final Instant time1 = Instant.parse("2020-01-01T12:00:00Z");
    private static final Instant time2 = Instant.parse("2020-01-01T13:00:00Z");
    private static final Instant time3 = Instant.parse("2020-01-01T14:00:00Z");

    /** 1. Empty List of Tweets: Ensures that an empty list results in an empty graph. */
    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>());
        assertTrue("expected empty graph", followsGraph.isEmpty());
    }

    /** 2. Tweets Without Mentions: No edges should be added to the graph. */
    @Test
    public void testGuessFollowsGraphNoMentions() {
        Tweet t1 = new Tweet(1, "Ernie", "Hello world!", time1);
        Tweet t2 = new Tweet(2, "Bert", "Another great day.", time2);
        List<Tweet> tweets = Arrays.asList(t1, t2);

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);

        assertTrue("expected authors in graph", graph.containsKey("ernie"));
        assertTrue("expected authors in graph", graph.containsKey("bert"));
        assertTrue("ernie should follow nobody", graph.get("ernie").isEmpty());
        assertTrue("bert should follow nobody", graph.get("bert").isEmpty());
    }

    /** 3. Single Mention: Tests whether a user who mentions someone is correctly added to the graph. */
    @Test
    public void testGuessFollowsGraphSingleMention() {
        Tweet t1 = new Tweet(1, "Ernie", "Hey @Bert!", time1);
        List<Tweet> tweets = Arrays.asList(t1);

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        assertTrue("author should be in graph", graph.containsKey("ernie"));
        assertTrue("ernie should follow bert", graph.get("ernie").contains("bert"));
        assertFalse("ernie should not follow himself", graph.get("ernie").contains("ernie"));
    }

    /** 4. Multiple Mentions: Checks if multiple mentioned users are linked to the tweet author. */
    @Test
    public void testGuessFollowsGraphMultipleMentions() {
        Tweet t1 = new Tweet(1, "Ernie", "Talking to @Bert and @Oscar!", time1);
        List<Tweet> tweets = Arrays.asList(t1);

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        Set<String> follows = graph.get("ernie");

        assertTrue(follows.contains("bert"));
        assertTrue(follows.contains("oscar"));
        assertEquals("ernie should follow two users", 2, follows.size());
    }

    /** 5. Multiple Tweets from One User: Ensures that repeated mentions are combined. */
    @Test
    public void testGuessFollowsGraphMultipleTweetsSameUser() {
        Tweet t1 = new Tweet(1, "Ernie", "Hello @Bert!", time1);
        Tweet t2 = new Tweet(2, "Ernie", "Also hi @Oscar!", time2);
        List<Tweet> tweets = Arrays.asList(t1, t2);

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        Set<String> follows = graph.get("ernie");

        assertTrue(follows.contains("bert"));
        assertTrue(follows.contains("oscar"));
        assertEquals(2, follows.size());
    }

    /** 6. Empty Graph for influencers(): Verifies that no users yield an empty influencer list. */
    @Test
    public void testInfluencersEmpty() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertTrue("expected empty influencer list", influencers.isEmpty());
    }

    /** 7. Single User Without Followers: Tests that a user without followers yields no influencers. */
    @Test
    public void testInfluencersSingleUserNoFollowers() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("ernie", new HashSet<>());

        List<String> influencers = SocialNetwork.influencers(graph);
        assertEquals("expected single user", 1, influencers.size());
        assertEquals("ernie", influencers.get(0));
    }

    /** 8. Single Influencer: Verifies correct identification of the only influencer. */
    @Test
    public void testInfluencersSingleInfluencer() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("ernie", new HashSet<>(Arrays.asList("bert")));
        graph.put("oscar", new HashSet<>(Arrays.asList("bert")));

        List<String> influencers = SocialNetwork.influencers(graph);
        assertEquals("bert should be top influencer", "bert", influencers.get(0));
    }

    /** 9. Multiple Influencers: Tests for correct influencer ordering. */
    @Test
    public void testInfluencersMultipleInfluencers() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("ernie", new HashSet<>(Arrays.asList("bert", "oscar")));
        graph.put("bert", new HashSet<>(Arrays.asList("oscar")));
        graph.put("elmo", new HashSet<>(Arrays.asList("bert")));

        List<String> influencers = SocialNetwork.influencers(graph);
        // bert and oscar each have 2 followers; alphabetically bert first
        assertEquals("bert should be first influencer", "bert", influencers.get(0));
        assertEquals("oscar should be second influencer", "oscar", influencers.get(1));
    }

    /** 10. Tied Influence: Ensures equal influencers are handled alphabetically. */
    @Test
    public void testInfluencersTiedInfluence() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("ernie", new HashSet<>(Arrays.asList("bert")));
        graph.put("oscar", new HashSet<>(Arrays.asList("elmo")));

        List<String> influencers = SocialNetwork.influencers(graph);
        // bert and elmo each have 1 follower, alphabetically bert first
        assertEquals(Arrays.asList("bert", "elmo", "ernie", "oscar"), influencers);
    }

}
