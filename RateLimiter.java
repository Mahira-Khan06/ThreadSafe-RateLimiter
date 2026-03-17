import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Iterator;
import java.util.Map;

public class RateLimiter {

    private final int maxRequests;
    private final long windowSizeMillis;

    private AtomicInteger totalRequests = new AtomicInteger(0);
    private AtomicInteger allowedRequests = new AtomicInteger(0);
    private AtomicInteger rejectedRequests = new AtomicInteger(0);

    private final long startTime = System.currentTimeMillis(); 

    private static class UserWindow {
        long windowStart;
        AtomicInteger requestCount = new AtomicInteger(0);

        AtomicInteger totalRequests = new AtomicInteger(0);
        AtomicInteger allowedRequests = new AtomicInteger(0);
        AtomicInteger rejectedRequests = new AtomicInteger(0);

        UserWindow(long windowStart) {
            this.windowStart = windowStart;
        }
    }

    private final ConcurrentHashMap<String, UserWindow> users = new ConcurrentHashMap<>();

    public RateLimiter(int maxRequests, long windowSizeMillis) {
        this.maxRequests = maxRequests;
        this.windowSizeMillis = windowSizeMillis;

        startCleanupThread();
    }

    public boolean allow(String userId) {

        long now = System.currentTimeMillis();
        totalRequests.incrementAndGet();

        users.putIfAbsent(userId, new UserWindow(now));
        UserWindow window = users.get(userId);

        synchronized (window) {

            window.totalRequests.incrementAndGet();

            if (now - window.windowStart > windowSizeMillis) {
                window.windowStart = now;
                window.requestCount.set(0);
            }

            if (window.requestCount.get() < maxRequests) {

                window.requestCount.incrementAndGet();

                allowedRequests.incrementAndGet();
                window.allowedRequests.incrementAndGet();

                return true;

            } else {

                rejectedRequests.incrementAndGet();
                window.rejectedRequests.incrementAndGet();

                return false;
            }
        }
    }

    public void cleanupExpiredUsers() {

        long now = System.currentTimeMillis();

        Iterator<Map.Entry<String, UserWindow>> it = users.entrySet().iterator();

        while (it.hasNext()) {

            Map.Entry<String, UserWindow> entry = it.next();
            UserWindow window = entry.getValue();

            if (now - window.windowStart > windowSizeMillis * 2) {
                it.remove();
            }
        }
    }

    private void startCleanupThread() {

        Thread cleaner = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(10000);
                    cleanupExpiredUsers();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        cleaner.setDaemon(true);
        cleaner.start();
    }

    public void printStats() {

        System.out.println("\n========== GLOBAL RATE LIMITER STATS ==========");
        System.out.println("Rate Limit: " + maxRequests + " requests per "
                + (windowSizeMillis / 1000) + " seconds");

        System.out.println("Active Users: " + users.size());

        System.out.println("Total Requests: " + totalRequests.get());
        System.out.println("Allowed Requests: " + allowedRequests.get());
        System.out.println("Rejected Requests: " + rejectedRequests.get());

        int total = totalRequests.get();

        if (total > 0) {

            double successRate = (double) allowedRequests.get() / total;
            System.out.println("Success Rate: " + successRate);

            double percentage = successRate * 100;
            System.out.println("Success Percentage: "
                    + String.format("%.2f", percentage) + "%");
        }

        long elapsedTime = System.currentTimeMillis() - startTime;
        if (elapsedTime > 0) {
            double rps = (double) totalRequests.get() / (elapsedTime / 1000.0);
            System.out.println("Throughput (req/sec): " + String.format("%.2f", rps));
        }

        System.out.println("===============================================");
    }

    public void printUserStats() {

        System.out.println("\n============= PER USER STATS =============");

        for (String user : users.keySet()) {

            UserWindow window = users.get(user);

            int total = window.totalRequests.get();
            int allowed = window.allowedRequests.get();

            double successRate = 0;

            if (total > 0) {
                successRate = (double) allowed / total;
            }

            System.out.println("User: " + user);
            System.out.println("  Total Requests: " + total);
            System.out.println("  Allowed Requests: " + allowed);
            System.out.println("  Rejected Requests: " + window.rejectedRequests.get());
            System.out.println("  Success Rate: " + String.format("%.2f", successRate * 100) + "%");
        }

        System.out.println("==========================================");
    }

    public static void main(String[] args) throws InterruptedException {

        RateLimiter limiter = new RateLimiter(3, 5000);

        String[] users = {"user1", "user2", "user3"};

        Thread[] threads = new Thread[5];

        for (int i = 0; i < threads.length; i++) {

            threads[i] = new Thread(() -> {

                for (int j = 0; j < 10; j++) {

                    String user = users[(int)(Math.random() * users.length)];

                    boolean allowed = limiter.allow(user);

                    System.out.println("[" + Thread.currentThread().getName() + "] "
                            + user + " allowed: " + allowed);

                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

            });

            threads[i].start();
        }

        for (Thread t : threads) {
            t.join();
        }

        limiter.printStats();
        limiter.printUserStats();
    }
}
