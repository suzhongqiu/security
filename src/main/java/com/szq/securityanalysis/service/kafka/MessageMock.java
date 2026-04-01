package com.szq.securityanalysis.service.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author szq
 * @Description TODO
 * @Date 2026/3/26 0:04
 * @Version 1.0.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageMock implements Serializable {

    private Integer id;

    private String message;
}
