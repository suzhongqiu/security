package com.szq.securityanalysis.service.impl;

import com.szq.securityanalysis.common.utils.DistributedLockUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @Author szq
 * @Description 分布式锁测试类
 * @Date 2026/4/14
 * @Version 1.0.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@Slf4j
public class DistributedLockTest {

    @Autowired
    private DistributedLockUtil distributedLockUtil;

    /**
     * 测试基本锁功能
     */
    @Test
    public void testBasicLock() {
        String lockKey = "test:basic:lock";
        
        // 获取锁
        boolean locked = distributedLockUtil.tryLock(lockKey, 3, 10, TimeUnit.SECONDS);
        log.info("获取锁结果: {}", locked);
        
        if (locked) {
            try {
                // 模拟业务处理
                Thread.sleep(1000);
                log.info("业务处理完成");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                distributedLockUtil.unlock(lockKey);
                log.info("锁已释放");
            }
        }
    }

    /**
     * 测试并发场景下的锁
     */
    @Test
    public void testConcurrentLock() throws InterruptedException {
        String lockKey = "test:concurrent:lock";
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < threadCount; i++) {
            final int threadNum = i;
            executor.submit(() -> {
                try {
                    boolean locked = distributedLockUtil.tryLock(lockKey, 2, 5, TimeUnit.SECONDS);
                    if (locked) {
                        try {
                            log.info("线程 {} 获取锁成功", threadNum);
                            // 模拟业务处理
                            Thread.sleep(500);
                            successCount.incrementAndGet();
                        } finally {
                            distributedLockUtil.unlock(lockKey);
                            log.info("线程 {} 释放锁", threadNum);
                        }
                    } else {
                        log.warn("线程 {} 获取锁失败", threadNum);
                        failCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        long endTime = System.currentTimeMillis();
        log.info("并发测试完成 - 总耗时: {}ms, 成功: {}, 失败: {}", 
                endTime - startTime, successCount.get(), failCount.get());
    }

    /**
     * 测试公平锁
     */
    @Test
    public void testFairLock() throws InterruptedException {
        String lockKey = "test:fair:lock";
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadNum = i;
            executor.submit(() -> {
                RLock fairLock = distributedLockUtil.getFairLock(lockKey);
                try {
                    boolean locked = fairLock.tryLock(5, 10, TimeUnit.SECONDS);
                    if (locked) {
                        try {
                            log.info("线程 {} 获取公平锁", threadNum);
                            Thread.sleep(300);
                        } finally {
                            fairLock.unlock();
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();
        log.info("公平锁测试完成");
    }

    /**
     * 测试读写锁
     */
    @Test
    public void testReadWriteLock() throws InterruptedException {
        String lockKey = "test:readwrite:lock";
        int readerCount = 5;
        int writerCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(readerCount + writerCount);
        CountDownLatch latch = new CountDownLatch(readerCount + writerCount);

        // 启动读线程
        for (int i = 0; i < readerCount; i++) {
            final int threadNum = i;
            executor.submit(() -> {
                RLock readLock = distributedLockUtil.getReadLock(lockKey);
                readLock.lock();
                try {
                    log.info("读线程 {} 获取读锁", threadNum);
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    readLock.unlock();
                    latch.countDown();
                }
            });
        }

        // 启动写线程
        for (int i = 0; i < writerCount; i++) {
            final int threadNum = i;
            executor.submit(() -> {
                RLock writeLock = distributedLockUtil.getWriteLock(lockKey);
                writeLock.lock();
                try {
                    log.info("写线程 {} 获取写锁", threadNum);
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    writeLock.unlock();
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();
        log.info("读写锁测试完成");
    }

    /**
     * 测试锁状态检查
     */
    @Test
    public void testLockStatus() {
        String lockKey = "test:status:lock";
        
        // 初始状态
        log.info("初始状态 - 是否锁定: {}", distributedLockUtil.isLocked(lockKey));
        
        // 获取锁
        distributedLockUtil.lock(lockKey, 5, TimeUnit.SECONDS);
        log.info("获取锁后 - 是否锁定: {}", distributedLockUtil.isLocked(lockKey));
        log.info("获取锁后 - 是否当前线程持有: {}", distributedLockUtil.isHeldByCurrentThread(lockKey));
        
        // 释放锁
        distributedLockUtil.unlock(lockKey);
        log.info("释放锁后 - 是否锁定: {}", distributedLockUtil.isLocked(lockKey));
    }

    /**
     * 测试超时自动释放
     */
    @Test
    public void testAutoRelease() throws InterruptedException {
        String lockKey = "test:auto:release";
        
        // 获取锁，设置2秒后自动释放
        distributedLockUtil.lock(lockKey, 2, TimeUnit.SECONDS);
        log.info("获取锁成功，2秒后自动释放");
        
        // 等待3秒
        Thread.sleep(3000);
        
        // 检查锁是否已自动释放
        log.info("3秒后 - 是否锁定: {}", distributedLockUtil.isLocked(lockKey));
        
        // 应该可以重新获取锁
        boolean locked = distributedLockUtil.tryLock(lockKey);
        log.info("重新获取锁: {}", locked);
        
        if (locked) {
            distributedLockUtil.unlock(lockKey);
        }
    }
}
