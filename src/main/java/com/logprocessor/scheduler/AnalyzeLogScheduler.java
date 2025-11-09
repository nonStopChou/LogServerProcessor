package com.logprocessor.scheduler;

import com.logprocessor.usecase.log.dto.AnalyzeLogAndPushCommandInput;
import com.logprocessor.usecase.log.dto.AnalyzeLogAndPushCommandOutput;
import com.logprocessor.usecase.log.port.in.AnalyzeLogAndPushCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import static com.logprocessor.utils.DiskUtils.getLogDirectoryPath;

@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyzeLogScheduler {

    private static final String LOG_DIRECTORY = getLogDirectoryPath();
    private final AnalyzeLogAndPushCommand analyzeLogAndPushCommand;
    
    @Scheduled(cron = "*/2 * * * * ? ")
    @Scheduled(cron = "-")
    public void analyzeLog() {
        log.info("[START] Analyze Log Scheduler process start");
        try {
            AnalyzeLogAndPushCommandOutput output = analyzeLogAndPushCommand.execute(new AnalyzeLogAndPushCommandInput(LOG_DIRECTORY));
        } catch (Exception e) {
            log.error("Exception Occurred.", e);
        }
        
        log.info("[END] Analyze Log Scheduler process end.");
    }

}
