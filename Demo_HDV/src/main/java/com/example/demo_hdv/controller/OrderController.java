package com.example.demo_hdv.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
@RestController
public class OrderController {
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final ConcurrentHashMap<String, AtomicInteger> attemptCache = new ConcurrentHashMap<>();
    @GetMapping("/orders")
    public List<String> getOrders(@RequestParam String requestId) throws InterruptedException {
        attemptCache.putIfAbsent(requestId, new AtomicInteger(0));
        int currentAttempt = attemptCache.get(requestId).incrementAndGet();
        logger.info("Service B nhận Request [{}]. Lần thử thứ: {}", requestId, currentAttempt);

        if (currentAttempt <= 2) {
            logger.warn("-> Giả lập Cold Start: Sleep 60s...");
            Thread.sleep(60000);
        } else {
            logger.info("-> Server đã 'Warm up': Sleep 100ms...");
            Thread.sleep(100);
        }
        return Arrays.asList("Order #1", "Order #2", "Order #3", "Order #4", "Order #5"
                , "Order #6", "Order #7", "Order #8", "Order #9", "Order #10");
    }
}
