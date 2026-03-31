package com.learning.java.dsa.atlassian;

import java.util.HashMap;
import java.util.Map;

/**
 * https://leetcode.com/discuss/interview-question/5994275/Atalassian-or-SDE2-or-Reject
 *
 * Idea is that you are implementing a routing app which matchs the input based on wild card also.
 * There are some wild card like ?, +, *
 * Below implementation is taken from chat gpt
 */

class Node {
    private Map<String, Node> nodes;
    private boolean isEnd;
    Node() {
        this.nodes = new HashMap<>();
        this.isEnd = false; // By default faulse.
    }

    public void setEnd(boolean end) {
        this.isEnd = end;
    }

    public Map<String, Node> getNodes() {
        return nodes;
    }

    public boolean isEnd() {
        return isEnd;
    }
}

class Trie {
    private final Node root;

    Trie() {
        this.root = new Node();
    }

    // 2 public method insert and match
    public void insert(String path) {
        Node node = root;
        String[] paths = path.split("/");
        for(String p: paths) {
            if(!node.getNodes().containsKey(p)) {
                node.getNodes().put(p, new Node());
            }
            node = node.getNodes().get(p);
        }
        node.setEnd(true);
    }

    public boolean match(String path) {
        String[] paths = path.split("/");
        return match(this.root, paths, paths.length ,  0 );
    }

    private boolean match(Node node, String[] paths, int length, int index) {
        System.out.println("Index " + index);
        if(index >= length) {
            return node.isEnd();
        }
        // iterate through all the nodes children and match
         for(Map.Entry<String, Node> singleNode: node.getNodes().entrySet()) {
                if(singleNode.getKey().equals("?")) {
                    // Can match only one -i.e skip one node.
                    return match(singleNode.getValue(), paths, length, index+ 1);
                } else if(singleNode.getKey().equals("+")) {
                    // + have to match at least one node.
                    boolean result  = false;
                    for(int i = index ;i<length;i++) {
                        if(match(singleNode.getValue(), paths, length, i+1)) {
                            return true;
                        }
                    }
                } else  if(singleNode.getKey().equals("*")) {
                    // maps zero or more nodes.
                    if(match(singleNode.getValue(), paths, length, index));
                    // or match multiple nodes.
                    for(int i = index ;i<length;i++) {
                        if(match(singleNode.getValue(), paths, length, i+1)) {
                            return true;
                        }
                    }

                } else if(singleNode.getKey().equals(paths[index])) {
                    return match(singleNode.getValue(), paths, length, index + 1);
                }
            }
         return false;
    }
}
public class WildCardMatchingAlgo {

    public static void main(String[] args) {
        Trie trie = new Trie();

        // Insert routes with wildcard support
        trie.insert("/home/user/*");
        trie.insert("/home/user/?/profile");
        trie.insert("/home/user/+/profile");
        trie.insert("/home/*/profile");

        // Test cases to match routes
        System.out.println("/home/h/user/h/h/john/profile : " + trie.match("/home/h/user/h/h/john/profile ")); // true (matches ?)
//        System.out.println("/home/john/profile/profile : " +trie.match("/home/john/profile/profile")); // true (matches *)
//        System.out.println("/home/user/john/profile : " +trie.match("/home/user/john/profile")); // true (matches ?)
//        System.out.println("/home/user/profile : " + trie.match("/home/user/profile")); // false (doesn't match ? or +)
//        System.out.println("/home/john/extra/profile : " + trie.match("/home/john/extra/profile")); // true (matches +)
//        System.out.println("/home/admin/profile : " + trie.match("/home/admin/profile")); // true (matches *)
//        System.out.println("/home/user/john : " +trie.match("/home/user/john")); // false (no matching route)
    }
}
