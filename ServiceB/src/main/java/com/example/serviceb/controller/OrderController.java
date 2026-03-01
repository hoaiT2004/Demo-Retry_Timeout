package com.example.serviceb.controller;

import com.example.serviceb.model.Order;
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
    public List<Order> getOrders(@RequestParam String requestId) throws InterruptedException {
        attemptCache.putIfAbsent(requestId, new AtomicInteger(0));
        int currentAttempt = attemptCache.get(requestId).incrementAndGet();
        logger.info("Service B nhận Request [{}]. Lần thử thứ: {}", requestId, currentAttempt);

        if (currentAttempt <= 2) {
            logger.warn("-> Giả lập Cold Start: Sleep...");
            Thread.sleep(Integer.MAX_VALUE);
        } else {
            logger.info("-> Lần thứ 3");
        }
        System.out.println("ok");
        return Arrays.asList(
                new Order("Mì Ramen Đặc Biệt", 120000, "https://api.dicebear.com/7.x/bottts/svg?seed=ramen"),
                new Order("Sushi Cá Hồi", 250000, "https://api.dicebear.com/7.x/bottts/svg?seed=sushi"),
                new Order("Trà chanh", 450000, "https://api.dicebear.com/7.x/bottts/svg?seed=matcha"),
                new Order("Trà đào cảm sả", 400000, "https://api.dicebear.com/7.x/bottts/svg?seed=trachanh"),
                new Order("Trà quất", 350000, "https://api.dicebear.com/7.x/bottts/svg?seed=strawberry"),
                new Order("Trà chanh nha đam", 550000, "https://api.dicebear.com/7.x/bottts/svg?seed=matcha")
        );
    }
}
