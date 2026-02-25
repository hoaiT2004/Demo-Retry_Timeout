package com.example.demo_hdv_servicea.controller;

import com.example.demo_hdv_servicea.service.ServiceBClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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
            List<String> result;
            if (caseNum == 1) {
                result = serviceBClient.callCase1(requestId);
            } else if (caseNum == 2) {
                result = serviceBClient.callCase2(requestId);
            } else {
                result = serviceBClient.callCase3(requestId);
            }
            long duration = System.currentTimeMillis() - start;
            return ResponseEntity.ok("Thành công! Thời gian: " + duration + "ms. Data: " + result);
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - start;
            return ResponseEntity.internalServerError().body("Lỗi: " + e.getClass().getSimpleName() + ". Thời gian: " + duration + "ms");
        }
    }
}