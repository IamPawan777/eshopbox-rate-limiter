# Rate Limiter

Allows at most **N calls in any 1-second period**, even when many threads call it at once.

## Files
| File | Purpose |
|---|---|
| `RateLimiter.java` | Interface with `allowRequest()` |
| `SlidingWindowRateLimiter.java` | Implementation |
| `Main.java` | Demo with 100 threads and a limit of 10 |

## How it works
The limiter stores the time of each allowed call. On every request it:
1. removes times that are 1 second old or older;
2. returns `false` if N calls remain;
3. otherwise records the call and returns `true`.

## Thread safety
`allowRequest()` is `synchronized`, so only one thread can run it at a time on the
same limiter. Without this, two threads could both take the last slot. `ArrayDeque`
is also not thread-safe by itself.

## Design choices
- **Interface:** another algorithm can be added without changing the calling code.
- **Sliding window:** a fixed window can allow up to 2N calls around its reset.
- **`System.nanoTime()`:** not affected by changes to the system clock.

## Limitations and things I was unsure about
- It stores up to N timestamps, so a very large N uses more memory.
- It works inside one application only. Multiple servers would need a shared store such as Redis.
- Network delay could bunch calls together when they reach the channel.
- Rejected calls are not retried. The caller decides what to do.
