package com.szq.securityanalysis.service.impl;

import com.szq.securityanalysis.common.utils.DistributedLockUtil;
import com.szq.securityanalysis.service.DistributedLockService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @Author szq
 * @Description 分布式锁服务实现类
 * @Date 2026/4/14
 * @Version 1.0.0
 */
@Service
@Slf4j
public class DistributedLockServiceImpl implements DistributedLockService {

    @Autowired
    private DistributedLockUtil distributedLockUtil;

    @Override
    public String executeWithLock(String businessKey, String data) {
        String lockKey = "lock:business:" + businessKey;
        RLock lock = distributedLockUtil.getLock(lockKey);
        
        try {
            // 尝试获取锁，最多等待5秒，锁30秒后自动释放（防止死锁）
            boolean isLocked = lock.tryLock(5, 30, TimeUnit.SECONDS);
            
            if (!isLocked) {
                log.warn("获取分布式锁失败, businessKey: {}", businessKey);
                return "系统繁忙，请稍后重试";
            }
            
            log.info("成功获取分布式锁，开始执行业务, businessKey: {}, data: {}", businessKey, data);
            
            // 模拟业务处理
            Thread.sleep(1000);
            
            // 这里可以添加实际的业务逻辑
            String result = "业务处理成功, key: " + businessKey + ", data: " + data;
            
            log.info("业务执行完成, businessKey: {}", businessKey);
            return result;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("业务执行被中断, businessKey: {}", businessKey, e);
            return "业务执行被中断";
        } finally {
            // 确保锁被释放
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("释放分布式锁, businessKey: {}", businessKey);
            }
        }
    }

    @Override
    public String batchProcess(List<String> items) {
        if (items == null || items.isEmpty()) {
            return "没有需要处理的数据";
        }
        
        String lockKey = "lock:batch:process";
        RLock lock = distributedLockUtil.getLock(lockKey);
        
        try {
            // 批量处理需要更长的锁持有时间
            boolean isLocked = lock.tryLock(3, 60, TimeUnit.SECONDS);
            
            if (!isLocked) {
                log.warn("获取批量处理锁失败");
                return "系统正在执行其他批量任务，请稍后重试";
            }
            
            log.info("开始批量处理，数据量: {}", items.size());
            
            int successCount = 0;
            int failCount = 0;
            
            for (String item : items) {
                try {
                    // 处理单个项目
                    processItem(item);
                    successCount++;
                } catch (Exception e) {
                    log.error("处理项目失败, item: {}", item, e);
                    failCount++;
                }
            }
            
            String result = String.format("批量处理完成，成功: %d, 失败: %d", successCount, failCount);
            log.info(result);
            return result;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("批量处理被中断", e);
            return "批量处理被中断";
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("释放批量处理锁");
            }
        }
    }

    @Override
    public void scheduledTask() {
        String lockKey = "lock:scheduled:dailyTask";
        RLock lock = distributedLockUtil.getLock(lockKey);
        
        // 尝试获取锁，不等待，锁1小时后自动释放
        boolean isLocked = false;
        try {
            isLocked = lock.tryLock(0, 1, TimeUnit.HOURS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("定时任务获取锁被中断", e);
            return;
        }
        
        if (!isLocked) {
            log.info("定时任务已在其他实例中执行，跳过本次执行");
            return;
        }
        
        try {
            log.info("开始执行定时任务");
            
            // 执行定时任务逻辑
            executeDailyTask();
            
            log.info("定时任务执行完成");
        } catch (Exception e) {
            log.error("定时任务执行失败", e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("释放定时任务锁");
            }
        }
    }

    /**
     * 处理单个项目
     */
    private void processItem(String item) throws InterruptedException {
        // 模拟处理逻辑
        Thread.sleep(100);
        log.debug("处理项目: {}", item);
    }

    /**
     * 执行每日定时任务
     */
    private void executeDailyTask() throws InterruptedException {
        // 模拟定时任务逻辑
        Thread.sleep(2000);
        log.info("执行数据同步、清理等定时任务");
    }
}
