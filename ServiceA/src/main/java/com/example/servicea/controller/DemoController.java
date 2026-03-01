package com.example.servicea.controller;

import com.example.servicea.model.Order;
import com.example.servicea.service.ServiceBClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.UUID;
@RestController
public class DemoController {
    private final ServiceBClient serviceBClient;
    public DemoController(ServiceBClient serviceBClient) {
        this.serviceBClient = serviceBClient;
    }
    @GetMapping("/api/run")
    public ResponseEntity<?> runDemo(@RequestParam int caseNum) {
        // Tạo Request ID mới mỗi lần chạy để reset biến đếm ở Service B
        String requestId = "REQ-" + UUID.randomUUID().toString().substring(0, 8);
        long start = System.currentTimeMillis();
        try {
            List<Order> result;
            if (caseNum == 1) {
                result = serviceBClient.callCase1(requestId);
            } else if (caseNum == 2) {
                result = serviceBClient.callCase2(requestId);
            } else {
                result = serviceBClient.callCase3(requestId);
                serviceBClient.resetRetryCount();
            }

            long duration = System.currentTimeMillis() - start;
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "Thành công!");
            response.put("duration", duration);
            response.put("data", result);
//            System.out.println("result: " + result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - start;
            java.util.Map<String, Object> error = new java.util.HashMap<>();
            error.put("error", "Lỗi: " + e.getClass().getSimpleName());
            error.put("duration", duration);
            return ResponseEntity.internalServerError().body(error);
        }
    }
}