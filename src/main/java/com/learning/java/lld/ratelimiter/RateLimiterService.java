package com.learning.java.lld.ratelimiter;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Go through multiple rate limiter pattern and
 *
 * Rate limiter are the algorithm whic is used
 * 1. Token buket algorithm
 * 2. Leaking Bucket algorithm
 * 3. Fixed window algorithm
 * 4. Sliding window Log algorithm
 * 5. Sliding window counter algorithm
 *
 */

interface RateLimiterAlgo {
    public boolean request(UUID clientId);
}
class RateLimiterClient {

    private List<UUID> clients;
    RateLimiterClient(int count) {
        this.clients = new ArrayList<>();
        for(int i=0;i<count;i++)
            clients.add(UUID.randomUUID());

    }

    public void generateTraffic(RateLimiterAlgo rateLimiterAlgo, int requestPerSec) {
        ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(1);
        scheduledExecutorService.scheduleAtFixedRate(() -> {
            clients.stream().limit(requestPerSec).forEach(clientId -> {
                boolean isAllowed = rateLimiterAlgo.request(clientId);
                System.out.println(clientId.toString() + " : allowed : " + isAllowed);
            });
            System.out.println();
        }, 0, 1, TimeUnit.SECONDS);

    }
}

/**
 * Idea is that we will calculate average of request passed in previous window.
 * Below code is simply calculating the window and removing if window has to be removed . (o(n)
 * //but actually sliding window counter does not need to go through all of them. It calculate average of the sliding window algorithm
 *
 *
 */
class SlidingWindowCounterRateLimiter {
    private final int maxRequests; // Maximum number of requests allowed per average window
    private final long windowSizeInMillis; // Time window in milliseconds
    private final int numWindows; // Number of sub-windows for averaging
    private final ConcurrentHashMap<Long, AtomicInteger> requestCounts; // Counter for each time slot
    private final ReentrantLock lock; // Lock for concurrency control

    /**
     * Constructor to initialize the Sliding Window Counter Rate Limiter.
     *
     * @param maxRequests        Maximum number of requests allowed in the average time window.
     * @param windowSizeInMillis Size of the sliding window in milliseconds.
     * @param numWindows         Number of sub-windows within the sliding window.
     */
    public SlidingWindowCounterRateLimiter(int maxRequests, long windowSizeInMillis, int numWindows) {
        this.maxRequests = maxRequests;
        this.windowSizeInMillis = windowSizeInMillis;
        this.numWindows = numWindows;
        this.requestCounts = new ConcurrentHashMap<>();
        this.lock = new ReentrantLock();
    }

    /**
     * Attempts to allow a request based on the sliding window average counter algorithm.
     *
     * @return true if the request is allowed, false if rejected.
     */
    public boolean allowRequest() {
        long currentTime = System.currentTimeMillis();
        long currentWindow = currentTime / (windowSizeInMillis / numWindows) * (windowSizeInMillis / numWindows);

        lock.lock();
        try {
            // Remove expired windows
            requestCounts.keySet().removeIf(timestamp -> timestamp < currentTime - windowSizeInMillis);

            // Increment counter for the current window
            requestCounts.computeIfAbsent(currentWindow, k -> new AtomicInteger(0)).incrementAndGet();

            // Calculate average requests across all active windows
            int totalCount = requestCounts.values().stream().mapToInt(AtomicInteger::get).sum();
            double averageRate = (double) totalCount / numWindows;
            return averageRate <= maxRequests;
        } finally {
            lock.unlock();
        }
    }
};

/**
 * Based on sliding window but logs, the timestamp of request.
 * Uses request log and remove all the request which are present during that window.
 *
 */
class SliderWindowLogAlgorithm {

    // These two attribute determines request per second logic
    private int maxRequest;
    private Long windowSizeInMill;
    private Queue<Long> requestTimeStampInMs;
    private ReentrantLock lock;

    SliderWindowLogAlgorithm(int cap, Long windowSizeInMill) {
        this.maxRequest = cap;
        this.windowSizeInMill = windowSizeInMill;
        this.lock = new ReentrantLock();
        this.requestTimeStampInMs = new LinkedList<>();
    }

    public boolean allowRequest() {
        Long currentTimeStamp = System.currentTimeMillis();
        lock.lock();
        try {
            // empty the request present in the queue
            while(!requestTimeStampInMs.isEmpty() && currentTimeStamp - requestTimeStampInMs.peek() > windowSizeInMill) {
                requestTimeStampInMs.poll();
            }
            if(requestTimeStampInMs.size() < this.maxRequest) {
                requestTimeStampInMs.add(currentTimeStamp);
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }
};

/**
 * Leaky bucket would be having a fixed leak rate.
 * and a bucket size..
 * if bucket size is maximum , no water can be added i.e no client can be added and it would decline the request.
 *
 */
class LeakyBucketAlgorithm {
    // Simple leaky bucket without customer Id and all
    private final int capacity;
    private final int leakRate; // Req / sec for leak
    private final AtomicInteger water;

    LeakyBucketAlgorithm(int cap, int leakRate) {
        this.capacity = cap;
        this.leakRate = leakRate;
        this.water = new AtomicInteger(0);
        ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(1);
        scheduledExecutorService.scheduleAtFixedRate(this::leak,
                0, 1000/leakRate, TimeUnit.MILLISECONDS);
    }

    public boolean isAllowed() {
        if(water.get() < this.capacity) {
            water.incrementAndGet();
            return true;
        }
        return false;
    }

    public void leak() {
        if (water.get() > 0) {
            water.decrementAndGet(); // Leak one request , as leak rate is already being controlled by schedule thread pool executor.

        }
    }

}

class TokenBucketAlgorithm implements RateLimiterAlgo {
    // Based on user id
    private ConcurrentHashMap<UUID, TokenBucket> userToTokenBucketMap;
    private int maxTokens;
    private TimeUnit timeUnit;
    private Long intervalRefillTime;
    private final ScheduledExecutorService scheduledExecutorService;
    TokenBucketAlgorithm(int tokens, Long refillTime, TimeUnit timeUnit) {
        this.userToTokenBucketMap = new ConcurrentHashMap<>();
        this.maxTokens = tokens;
        this.intervalRefillTime = timeUnit.toMillis(refillTime);
        this.scheduledExecutorService = Executors.newScheduledThreadPool(1);
        this.timeUnit = timeUnit;
        startRefill();
    }

    public boolean request(UUID customerId) {
        // Check if customer is allowed.
        userToTokenBucketMap.computeIfAbsent(customerId, id -> new TokenBucket(System.currentTimeMillis(), maxTokens));

        TokenBucket tokenBucket = userToTokenBucketMap.get(customerId);
        synchronized (tokenBucket) {
            if(tokenBucket.getTokens() > 0) {
                tokenBucket.decreaseToken();
                return true;
            }
            if(tokenBucket.getCredit() > 0) {
                tokenBucket.decreaseCreditCount();
                return true;
            }
            return false;
        }
    }


    private void startRefill() {

        scheduledExecutorService.scheduleAtFixedRate(() -> {
            System.out.println("Started Refiller");
            long currentTimeInMilliSec = System.currentTimeMillis();
            userToTokenBucketMap.entrySet().forEach(uuidTokenBucketEntry -> {
                TokenBucket tokenBucket = uuidTokenBucketEntry.getValue();
                if(tokenBucket.getLastRefillTimeInMilliSec() + intervalRefillTime <= currentTimeInMilliSec) {
                    //refill the token bucket
                    synchronized (tokenBucket) {
                        // update credit as well, for remaining amount.
                        tokenBucket.addToCredit(maxTokens - tokenBucket.getTokens());
                        tokenBucket.setTokens(Math.min(maxTokens, tokenBucket.getTokens() + maxTokens));

                        tokenBucket.updateLastRefillTime(currentTimeInMilliSec);
                    }
                }
            });
            System.out.println("Ended Refiller");
        }, intervalRefillTime, intervalRefillTime, TimeUnit.MILLISECONDS);

    }


    class TokenBucket {
        private Long lastRefillTimeInMilliSec;
        private int tokens;
        private int credit;

        TokenBucket(Long lastFillTime, int maxToken) {
            this.lastRefillTimeInMilliSec = lastFillTime;
            this.tokens = maxToken;
            this.credit = 0;
        }

        public int getTokens() {
            return tokens;
        }

        public void addToCredit(int count) {
            this.credit += count;
        }

        public int getCredit() {
            return credit;
        }
        public void decreaseCreditCount() {
            this.credit -= 1;
        }

        public void setTokens(int tokens) {
            this.tokens = tokens;
        }

        public Long getLastRefillTimeInMilliSec() {
            return lastRefillTimeInMilliSec;
        }

        public void decreaseToken() {this.tokens--;}

        public void updateLastRefillTime(Long lastRefill) {
            this.lastRefillTimeInMilliSec = lastRefill;
        }
    }
}
public class RateLimiterService {

    public static void main(String[] args) throws Exception{
       // TokenBucketAlgorithm tokenBucketAlgorithm = new TokenBucketAlgorithm(3, Long.valueOf(3), TimeUnit.SECONDS);
       // RateLimiterClient rateLimiterClient = new RateLimiterClient(20);
       // rateLimiterClient.generateTraffic(tokenBucketAlgorithm, 2);

//        LeakyBucketAlgorithm leakyBucketAlgorithm = new LeakyBucketAlgorithm(5, 5);
//        for(int i=0;i<100;i++) {
//            System.out.println("Allowed: " + leakyBucketAlgorithm.isAllowed());
//            Thread.sleep(100);
//        }

        SliderWindowLogAlgorithm sliderWindowLogAlgorithm = new SliderWindowLogAlgorithm(5, Long.valueOf(1000));
        for(int i=0;i<100;i++) {
            System.out.println("Allowed: " + sliderWindowLogAlgorithm.allowRequest());
            Thread.sleep(100);
        }
    }
}
