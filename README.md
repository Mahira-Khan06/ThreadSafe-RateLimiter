# 🚀 Thread-Safe Rate Limiter - A thread-safe Java rate limiter simulating real-world API traffic with concurrency, per-user isolation, and performance metrics.

## 📌 What is this?

This project is a **thread-safe rate limiter** built in Java.

It limits how many requests a user can make within a fixed time window.  
If the limit is exceeded, further requests are rejected.

---

## 🧠 Features

- Fixed window rate limiting  
- Thread-safe implementation  
- Handles concurrent requests  
- Per-user request tracking  
- Global and per-user statistics  
- Success rate calculation  
- Automatic cleanup of inactive users  
- Background cleanup thread  
- Throughput calculation (requests per second)  

---

## ⚙️ How It Works

- Each user has a request counter and time window  
- If requests are within limit → allowed  
- If limit exceeded → rejected  
- Window resets after specified time  

---

## ▶️ How to Run

### 1. Compile
```bash
javac RateLimiter.java
```

### 2. Run
```bash
java RateLimiter
```

## 🛠️ Tech Stack

- Java  
- ConcurrentHashMap  
- AtomicInteger  
- Multithreading  
- Synchronization (synchronized blocks)  

---
## 📌 Simulation Note

This project simulates multiple users making requests automatically.

- Users (`user1`, `user2`, `user3`) are predefined  
- Requests are generated randomly across multiple threads  
- This helps demonstrate real-world concurrent API traffic  

No manual input is required to run the simulation.

## 🎯 Why this project?

This project demonstrates:
Concurrency handling
Thread safety
Efficient data structures
Real-world backend system design
Rate limiting algorithms used in production systems

-- 🧩 Key Concepts Used

O(1) operations using hashing
Per-user locking strategy
Atomic counters for thread safety
Background maintenance tasks
Performance monitoring (RPS, success rate)



