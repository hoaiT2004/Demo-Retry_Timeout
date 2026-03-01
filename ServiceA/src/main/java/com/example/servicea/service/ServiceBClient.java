package com.example.servicea.service;

import com.example.servicea.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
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
    public List<Order> callCase1(String requestId) {
        logger.info("[Case 1] Gọi Service B (No Timeout)... ReqID: {}", requestId);
        String url = "http://localhost:8081/orders?requestId=" + requestId;
        // Dùng mảng Object để demo đơn giản
        return noTimeoutRestTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<Order>>() {
        }).getBody();
    }

    // CASE 2: Gọi Service B có Timeout 2s -> Sẽ lỗi ngay sau 2s
    public List<Order> callCase2(String requestId) {
        logger.info("[Case 2] Gọi Service B (Timeout 2s)... ReqID: {}", requestId);
        try {
            String url = "http://localhost:8081/orders?requestId=" + requestId;
            return timeoutRestTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<Order>>() {
            }).getBody();
        } catch (ResourceAccessException e) {
            logger.error("[Case 2] Lỗi Timeout! (Đúng kỳ vọng)");
            throw e; // Ném lỗi ra để Controller bắt
        }
    }

    // CASE 3: Gọi Service B có Timeout 2s + Retry 3 lần
    private int retryCount = 0;
    @Retryable(value = {ResourceAccessException.class}, maxAttempts = 3, backoff = @Backoff(delay = 100))
    public List<Order> callCase3(String requestId) {
        retryCount++;
        logger.info("[Case 3] Gọi Service B (Retry)... ReqID: {}, lần {}", requestId, retryCount);
        try {
            String url = "http://localhost:8081/orders?requestId=" + requestId;
            return timeoutRestTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<Order>>() {
            }).getBody();
        } catch (ResourceAccessException e) {
            throw e; // bắt buộc re-throw để @Retryable tiếp tục retry
        }
    }

    public void resetRetryCount() {
        this.retryCount = 0;
    }
}