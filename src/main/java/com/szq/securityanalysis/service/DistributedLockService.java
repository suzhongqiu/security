package com.szq.securityanalysis.service;

/**
 * @Author szq
 * @Description 分布式锁服务接口
 * @Date 2026/4/14
 * @Version 1.0.0
 */
public interface DistributedLockService {

    /**
     * 执行需要分布式锁保护的业务
     * @param businessKey 业务key
     * @param data 业务数据
     * @return 执行结果
     */
    String executeWithLock(String businessKey, String data);

    /**
     * 批量处理（使用分布式锁保证原子性）
     * @param items 待处理项
     * @return 处理结果
     */
    String batchProcess(java.util.List<String> items);

    /**
     * 定时任务（防止多实例重复执行）
     */
    void scheduledTask();
}
