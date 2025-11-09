package com.logprocessor.adapter.concurrent;

import com.logprocessor.usecase.log.port.out.CacheRepository;
import com.logprocessor.usecase.log.port.out.FileRepository;
import com.logprocessor.entity.bo.AnalysisResult;
import com.logprocessor.entity.bo.LogEntry;
import com.logprocessor.usecase.log.port.out.StreamRepository;
import lombok.extern.slf4j.Slf4j;
import com.logprocessor.usecase.log.port.out.Analyzer;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.stream.Stream;

@Slf4j
public record LogAnalysisTask(String filePath, 
                              Analyzer logAnalyzer,
                              FileRepository fileRepository,
                              CacheRepository cacheRepository,
                              StreamRepository streamRepository
) implements Callable<AnalysisResult> {

    
    @Override
    public AnalysisResult call() throws Exception {
        Instant startTime = Instant.now();
        long currentModifiedTime = fileRepository.getLastModifiedTime(this.filePath);
        Optional<AnalysisResult> cache = cacheRepository.getCachedResult(this.filePath, currentModifiedTime);
        AnalysisResult result;
        if(cache.isPresent()) {
            log.info("Cache HIT for {}", this.filePath);
            result = cache.get();
        } else {
            log.info("Cache Loss for {}", this.filePath);
            Stream<LogEntry> logEntryList = fileRepository.parseLogFile(filePath);
            result = logAnalyzer.analyze(this.filePath, logEntryList);
            cacheRepository.saveResultToCache(this.filePath, currentModifiedTime, result);
            log.info("Save Result to Cache for {}", this.filePath);
        }
        long totalProcessingTimeMs = Duration.between(startTime, Instant.now()).toMillis();
        log.info("Total processing time for {} file [{}]: {} ms", result.totalLines(), this.filePath, totalProcessingTimeMs);
        streamRepository.broadcastToAll(result);
        return result;
    }

}
