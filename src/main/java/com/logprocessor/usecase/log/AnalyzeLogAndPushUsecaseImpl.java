package com.logprocessor.usecase.log;

import com.logprocessor.adapter.concurrent.LogAnalysisTask;
import com.logprocessor.entity.bo.AnalysisResult;
import com.logprocessor.usecase.log.dto.AnalyzeLogAndPushCommandInput;
import com.logprocessor.usecase.log.dto.AnalyzeLogAndPushCommandOutput;
import com.logprocessor.usecase.log.port.in.AnalyzeLogAndPushCommand;
import com.logprocessor.usecase.log.port.out.Analyzer;
import com.logprocessor.usecase.log.port.out.CacheRepository;
import com.logprocessor.usecase.log.port.out.FileRepository;
import com.logprocessor.usecase.log.port.out.StreamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static com.logprocessor.utils.DiskUtils.printMemoryUsage;

@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyzeLogAndPushUsecaseImpl implements AnalyzeLogAndPushCommand {
    
    private final Analyzer logAnalyzer;
    private final FileRepository fileRepository;
    
    @Qualifier("logAnalysisExecutor")
    private final ThreadPoolTaskExecutor logAnalysisExecutor;
    
    private final CacheRepository cacheRepository;
    
    private final StreamRepository streamRepository;

    @Override
    public AnalyzeLogAndPushCommandOutput execute(AnalyzeLogAndPushCommandInput input) throws IOException {

        List<AnalysisResult> resultList = new ArrayList<>();

        Instant startTime = Instant.now();

        List<String> filenameList = fileRepository.listFilesInFolder(input.folderPath());

        List<LogAnalysisTask> tasks = filenameList.stream()
                .map(filename -> input.folderPath() + "/" + filename)
                .map(filePath -> new LogAnalysisTask(filePath, logAnalyzer, fileRepository, cacheRepository, streamRepository))
                .toList();

        try {
            printMemoryUsage();
            ExecutorService service = logAnalysisExecutor.getThreadPoolExecutor();
            List<Future<AnalysisResult>> futures = service.invokeAll(tasks);

            for(var future : futures) {
                try {
                    resultList.add(future.get());
                } catch (ExecutionException e) {
                    log.error("Log analysis task failed for one file.", e.getCause());
                }
            }
            
        } catch (InterruptedException e) {
            log.error("Analysis execution interrupted.", e);
            Thread.currentThread().interrupt(); // 重新設置中斷標誌
        } finally {
            printMemoryUsage();
        }

        long totalProcessingTimeMs = Duration.between(startTime, Instant.now()).toMillis();
        log.info("Total processing time for {} files: {} ms", resultList.size(), totalProcessingTimeMs);

        return new AnalyzeLogAndPushCommandOutput(resultList);
    }


}
