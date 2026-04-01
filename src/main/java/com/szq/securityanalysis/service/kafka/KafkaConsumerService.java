package com.szq.securityanalysis.service.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

/**
 * @Author szq
 * @Description TODO
 * @Date 2026/3/23 23:42
 * @Version 1.0.0
 */
@Service
@Slf4j
public class KafkaConsumerService {
    @KafkaListener(topics = "my-topic", groupId = "my-group")
    @Retryable(value = {IOException.class, TimeoutException.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void listen(MessageMock message) {
        // if(message.contains("error")){
        //     throw new RuntimeException("处理失败、触发重试" + message);
        // }
        log.info("【接受到消息][线程:{} 消息内容：{}]", Thread.currentThread().getName(), message);
        // System.out.println("Received Message in group my-group: " + message);
        // 模拟抛出一次一行
        throw new RuntimeException("MOCK Handle Exception Happened");
    }
}
