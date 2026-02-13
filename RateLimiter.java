import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimiter {

    private final int maxRequests;
    private final long windowSizeMillis;

    private static class UserWindow {
        long windowStart;
        AtomicInteger requestCount = new AtomicInteger(0);

        UserWindow(long windowStart) {
            this.windowStart = windowStart;
        }
    }

    private final ConcurrentHashMap<String, UserWindow> users = new ConcurrentHashMap<>();

    public RateLimiter(int maxRequests, long windowSizeMillis) {
        this.maxRequests = maxRequests;
        this.windowSizeMillis = windowSizeMillis;
    }

    public boolean allow(String userId) {
        long now = System.currentTimeMillis();

        users.putIfAbsent(userId, new UserWindow(now));
        UserWindow window = users.get(userId);

        synchronized (window) {
            if (now - window.windowStart > windowSizeMillis) {
                window.windowStart = now;
                window.requestCount.set(0);
            }

            if (window.requestCount.get() < maxRequests) {
                window.requestCount.incrementAndGet();
                return true;
            } else {
                return false;
            }
        }
    }
}
