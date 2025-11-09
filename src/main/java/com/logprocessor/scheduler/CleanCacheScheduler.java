package com.logprocessor.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.logprocessor.usecase.log.dto.CleanCacheCommandInput;
import com.logprocessor.usecase.log.dto.CleanCacheCommandOutput;
import com.logprocessor.usecase.log.port.in.CleanCacheCommand;

@Slf4j
@Component
@RequiredArgsConstructor
public class CleanCacheScheduler {

    private final CleanCacheCommand cleanCacheCommand;
    
//    @Scheduled(cron = "0 */5 * * * ?")
    @Scheduled(cron = "-")
    public void cleanupCache() {
        log.info("[START] Clean Cache Scheduler process start");
        CleanCacheCommandOutput output = cleanCacheCommand.execute(new CleanCacheCommandInput("START"));
        log.info("[END] Clean Cache Scheduler process end with result : {}", output.message());
    }

}
