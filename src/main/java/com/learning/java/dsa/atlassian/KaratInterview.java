package com.learning.java.dsa.atlassian;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Tuple<X, Y, Z> {
    public final X x;
    public final Y y;
    public final Z z;
    public Tuple(X x, Y y, Z z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
}
class ResourceUsagesCode {

    public void solve() {
        /**
         * Given a List strings, each string int the format <User_id,resource_id,ts>
         * Find each user’s start and end ts for accessing any resource. Solved in n^2 * logn
         *  Follow-up. find which resource was accessed the maximum number of times in a 5 minute window. Return the count and the times at which it was accessed.(list of ts in that window).
         */
        List<Tuple> tuples = new ArrayList<>();
        tuples.add(new Tuple("u1", "10", 12345));
        tuples.add(new Tuple("u1", "11", 12346));
        tuples.add(new Tuple("u2", "11", 12346));
        tuples.add(new Tuple("u3", "12", 12346));
        tuples.add(new Tuple("u1", "10", 12356));
        tuples.add(new Tuple("u2", "11", 12367));
        tuples.add(new Tuple("u1", "10", 12343));

        // Each of these will have two variables - min and max and update those accordinlgy
        Map<String, List<String>> userAccessTimeStamp;

        // For follow up 

    }
}
class DomainSubDomainCount {

    public void solve() {

        /**
         * Given a count-to-domain map, return the aggregate count along with sub-domain
         * 	Ex: Input : google.com -> 900, a.b.c.com -> 20 , b.c.com -> 30, c.com -> 10
         * 	Output:  google.com-> 900, a.b.c.com->20,b.c.com->30,c.com->10,com->960
         */
        Map<String, Integer> domainToCountMap = new HashMap<>();
        domainToCountMap.put("google.com", 900);
        domainToCountMap.put("a.b.c.com", 20);
        domainToCountMap.put("b.c.com", 30);
        domainToCountMap.put("c.com", 10);

        Map<String, Integer> answerMap = new HashMap<>();
        domainToCountMap.entrySet().forEach(values -> {
            String domain = values.getKey();
            List<String> subDomains = new ArrayList<>();
            for(int i=0;i<domain.length();i++) {
                if(domain.charAt(i) == '.') {
                    subDomains.add(domain.substring(i+1));
                }
            }
            subDomains.add(domain);
            subDomains.forEach(s -> {
                answerMap.merge(s, values.getValue(), Integer::sum);
            });
        });
        answerMap.entrySet().stream()
                .forEach(stringIntegerEntry -> {
                    System.out.println(stringIntegerEntry.getKey() + " :" + stringIntegerEntry.getValue());
                });
    }
}
public class KaratInterview {

    public static void main(String[] args) {
        DomainSubDomainCount domainSubDomainCount = new DomainSubDomainCount();
        domainSubDomainCount.solve();
    }
}
