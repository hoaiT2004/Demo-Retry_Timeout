package com.example.demo_hdv_servicea.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import java.util.Collections;
import java.util.List;
@Service
public class ServiceBClient {
    private static final Logger logger = LoggerFactory.getLogger(ServiceBClient.class);
    private final RestTemplate noTimeoutRestTemplate;
    private final RestTemplate timeoutRestTemplate;
    public ServiceBClient(@Qualifier("noTimeoutRestTemplate") RestTemplate noTimeoutRestTemplate,
                          @Qualifier("timeoutRestTemplate") RestTemplate timeoutRestTemplate) {
        this.noTimeoutRestTemplate = noTimeoutRestTemplate;
        this.timeoutRestTemplate = timeoutRestTemplate;
    }
    // CASE 1: Gọi Service B mà không có Timeout -> Sẽ bị treo 60s
    public List<String> callCase1(String requestId) {
        logger.info("[Case 1] Gọi Service B (No Timeout)... ReqID: {}", requestId);
        String url = "http://localhost:8081/orders?requestId=" + requestId;
        // Dùng mảng Object để demo đơn giản
        return noTimeoutRestTemplate.getForObject(url, List.class);
    }
    // CASE 2: Gọi Service B có Timeout 2s -> Sẽ lỗi ngay sau 2s
    public List<String> callCase2(String requestId) {
        logger.info("[Case 2] Gọi Service B (Timeout 2s)... ReqID: {}", requestId);
        try {
            String url = "http://localhost:8081/orders?requestId=" + requestId;
            return timeoutRestTemplate.getForObject(url, List.class);
        } catch (ResourceAccessException e) {
            logger.error("[Case 2] Lỗi Timeout! (Đúng kỳ vọng)");
            throw e; // Ném lỗi ra để Controller bắt
        }
    }
    // CASE 3: Gọi Service B có Timeout 2s + Retry 3 lần
    // Lần 1 (0s): Fail
    // Lần 2 (2s): Fail
    // Lần 3 (4s): Success (Vì Service B đã qua 2 lần cold start)
    @Retryable(value = {ResourceAccessException.class}, maxAttempts = 3, backoff = @Backoff(delay = 100))
    public List<String> callCase3(String requestId) {
        logger.info("[Case 3] Gọi Service B (Retry)... ReqID: {}", requestId);
        String url = "http://localhost:8081/orders?requestId=" + requestId;
        return timeoutRestTemplate.getForObject(url, List.class);
    }
}