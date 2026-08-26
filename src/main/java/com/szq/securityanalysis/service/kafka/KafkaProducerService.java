package com.szq.securityanalysis.service.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;

import java.util.Random;

/**
 * @Author szq
 * @Description TODO
 * @Date 2026/3/23 23:40
 * @Version 1.0.0
 */
@Service
public class KafkaProducerService {
    private static final String TOPIC = "my-topic";
    @Autowired
    private KafkaTemplate<Object, Object> kafkaTemplate;
    public void sendMessage(String message) {
        kafkaTemplate.send(TOPIC, message);
        System.out.println("Message sent: " + message);
    }

    public ListenableFuture<SendResult<Object, Object>> sendMsgASync()  {
        // 模拟发送的消息
        Integer id = new Random().nextInt(100);
        MessageMock messageMock = new MessageMock(id,"messageSendByAsync-" + id);
        // 异步发送消息
        ListenableFuture<SendResult<Object, Object>> result = kafkaTemplate.send(TOPIC, messageMock);
        return result ;

    }

    public void sendCommonMessage(String topic, String userId,String message){
        ListenableFuture<SendResult<Object, Object>> send = kafkaTemplate.send(topic, userId, message);
        return;
    }
}
