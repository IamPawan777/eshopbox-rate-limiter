package com.eshopbox;

import java.util.ArrayDeque;
import java.util.Deque;

public class SlidingWindowRateLimiter implements RateLimiter {

//	@Override
//	public boolean allowRequest() {
//		// TODO Auto-generated method stub
//		return false;
//	}
	
	
	private static final long ONE_SECOND_IN_NANOS = 1_000_000_000L;

    private final int limit;
    private final Deque<Long> callTimes = new ArrayDeque<>();

    public SlidingWindowRateLimiter(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be greater than 0, but was " + limit);
        }
        this.limit = limit;
    }

    // synchronized: checking the count and recording the call happen as one step
    @Override
    public synchronized boolean allowRequest() {
        long now = System.nanoTime();
        removeExpiredCalls(now);

        if (callTimes.size() >= limit) {
            return false;
        }

        callTimes.addLast(now);
        return true;
    }

    // The oldest call is always at the front of the queue
    private void removeExpiredCalls(long now) {
        while (!callTimes.isEmpty() && now - callTimes.peekFirst() >= ONE_SECOND_IN_NANOS) {
            callTimes.pollFirst();
        }
    }

}
