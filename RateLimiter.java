import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimiter {

    private final int maxRequests;
    private final long windowSizeMillis;

    private AtomicInteger totalRequests = new AtomicInteger(0);
    private AtomicInteger allowedRequests = new AtomicInteger(0);
    private AtomicInteger rejectedRequests = new AtomicInteger(0);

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
        totalRequests.incrementAndGet();

        users.putIfAbsent(userId, new UserWindow(now));
        UserWindow window = users.get(userId);

        synchronized (window) {
            // Reset window if expired
            if (now - window.windowStart > windowSizeMillis) {
                window.windowStart = now;
                window.requestCount.set(0);
            }

            if (window.requestCount.get() < maxRequests) {
                window.requestCount.incrementAndGet();
                allowedRequests.incrementAndGet();
                return true;
            } else {
                rejectedRequests.incrementAndGet();
                return false;
            }
        }
    }

    public void printStats() {
        System.out.println("\n===== Rate Limiter Stats =====");
        System.out.println("Total Requests: " + totalRequests.get());
        System.out.println("Allowed Requests: " + allowedRequests.get());
        System.out.println("Rejected Requests: " + rejectedRequests.get());

        int total = totalRequests.get();
        if (total > 0) {
            double successRate = (double) allowedRequests.get() / total;
            System.out.println("Success Rate: " + successRate);
        }
    }

    // Simple test simulation
    public static void main(String[] args) throws InterruptedException {

        RateLimiter limiter = new RateLimiter(3, 5000); // 3 requests per 5 seconds
        String user = "user1";

        for (int i = 1; i <= 5; i++) {
            boolean allowed = limiter.allow(user);
            System.out.println("Request " + i + " allowed: " + allowed);
            Thread.sleep(500); 
        }

        limiter.printStats();
    }
}
