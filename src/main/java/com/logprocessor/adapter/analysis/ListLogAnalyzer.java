package com.logprocessor.adapter.analysis;

import com.logprocessor.entity.LogLevel;
import com.logprocessor.entity.bo.AnalysisResult;
import com.logprocessor.entity.bo.LogEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.logprocessor.usecase.log.port.out.Analyzer;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class ListLogAnalyzer implements Analyzer {
    
    @Override
    public AnalysisResult analyze(String filePath, Stream<LogEntry> entries) {
        long size = 0;
        Map<String, Long> logLevelCounterMap = new HashMap<>();
        Set<String> uuidSets = new HashSet<>();
        LocalDateTime earliestTime = LocalDateTime.MAX;
        LocalDateTime latestTime = LocalDateTime.MIN;

        for(var logEntry : entries.toList()) {
            size++;
            logLevelCounterMap.merge(logEntry.logLevel().name(), 1L, Long::sum);
            uuidSets.add(logEntry.uuid());
            if (logEntry.timestamp().isBefore(earliestTime)) earliestTime = logEntry.timestamp();
            if (logEntry.timestamp().isAfter(latestTime)) latestTime = logEntry.timestamp();
        }

        long durationSeconds = Duration.between(earliestTime, latestTime).getSeconds();

        return new AnalysisResult(
                filePath,
                size,
                logLevelCounterMap.getOrDefault(LogLevel.ERROR.name(), 0L),
                logLevelCounterMap.getOrDefault(LogLevel.WARN.name(), 0L),
                logLevelCounterMap.getOrDefault(LogLevel.INFO.name(), 0L),
                uuidSets.size(),
                durationSeconds
        );
        
    }
    
}
