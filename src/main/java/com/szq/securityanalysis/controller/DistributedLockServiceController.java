package com.szq.securityanalysis.controller;

import com.szq.securityanalysis.service.DistributedLockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * @Author szq
 * @Description 分布式锁服务测试Controller
 * @Date 2026/4/14
 * @Version 1.0.0
 */
@RestController
@RequestMapping("/lock/service")
@Tag(name = "分布式锁服务测试接口")
@Slf4j
public class DistributedLockServiceController {

    @Autowired
    private DistributedLockService distributedLockService;

    /**
     * 测试带锁的业务执行
     */
    @PostMapping("/execute")
    @Operation(summary = "执行带分布式锁的业务")
    public String executeBusiness(@RequestParam String businessKey, 
                                  @RequestParam(required = false, defaultValue = "test_data") String data) {
        log.info("收到业务请求, businessKey: {}, data: {}", businessKey, data);
        return distributedLockService.executeWithLock(businessKey, data);
    }

    /**
     * 测试批量处理
     */
    @PostMapping("/batch")
    @Operation(summary = "批量处理（使用分布式锁）")
    public String batchProcess(@RequestBody List<String> items) {
        log.info("收到批量处理请求，数据量: {}", items.size());
        return distributedLockService.batchProcess(items);
    }

    /**
     * 测试批量处理（简单参数）
     */
    @GetMapping("/batch/simple")
    @Operation(summary = "批量处理简单示例")
    public String batchProcessSimple() {
        List<String> items = Arrays.asList("item1", "item2", "item3", "item4", "item5");
        log.info("收到简单批量处理请求");
        return distributedLockService.batchProcess(items);
    }

    /**
     * 测试定时任务锁
     */
    @PostMapping("/scheduled")
    @Operation(summary = "执行定时任务（防止重复执行）")
    public String executeScheduledTask() {
        log.info("手动触发定时任务");
        distributedLockService.scheduledTask();
        return "定时任务已触发";
    }

    /**
     * 并发测试示例
     * 实际使用时，多个请求会竞争同一个锁
     */
    @PostMapping("/concurrent/{id}")
    @Operation(summary = "并发测试示例")
    public String concurrentTest(@PathVariable String id) {
        String businessKey = "concurrent_test";
        log.info("并发测试请求, id: {}", id);
        
        // 所有请求使用相同的businessKey，会形成锁竞争
        return distributedLockService.executeWithLock(businessKey, "request_" + id);
    }
}
