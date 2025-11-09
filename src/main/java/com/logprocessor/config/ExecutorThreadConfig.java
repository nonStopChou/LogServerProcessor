package com.logprocessor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class ExecutorThreadConfig {

    private final static int THREAD_POOL_SIZE = 4;
    private final static int QUEUE_CAPACITY = 25; // 保持合理的佇列容量
    
    @Bean(name = "logAnalysisExecutor")
    public ThreadPoolTaskExecutor logAnalysisExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(THREAD_POOL_SIZE);
        executor.setMaxPoolSize(THREAD_POOL_SIZE);
        executor.setQueueCapacity(QUEUE_CAPACITY);
        executor.setThreadNamePrefix("Log-Analysis-");
        executor.initialize();
        return executor;
    }
    
}
