package com.logprocessor.adapter.analysis;

import com.logprocessor.entity.LogLevel;
import com.logprocessor.entity.bo.AnalysisResult;
import com.logprocessor.entity.bo.LogEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import com.logprocessor.usecase.log.port.out.Analyzer;

import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;


@Primary
@Component
@RequiredArgsConstructor
public class StreamLogAnalyzer implements Analyzer {
    
    @Override
    public AnalysisResult analyze(String filePath, Stream<LogEntry> logEntries) {
        
        AnalysisAccumulator finalAcc = logEntries.collect(
                AnalysisAccumulator::new,
                AnalysisAccumulator::accumulate,
                AnalysisAccumulator::combine
        );
        
        long durationSeconds = Duration.between(finalAcc.earliestTime, finalAcc.latestTime).getSeconds();
        
        Map<String, Long> counts = finalAcc.logLevelCounts;
        var fileName = Paths.get(filePath).getFileName().toString();
        
        return new AnalysisResult(
                fileName,
                finalAcc.size,
                counts.getOrDefault(LogLevel.ERROR.name(), 0L),
                counts.getOrDefault(LogLevel.WARN.name(), 0L),
                counts.getOrDefault(LogLevel.INFO.name(), 0L),
                finalAcc.uniqueUuids.size(),
                durationSeconds
        );
    }

    private static class AnalysisAccumulator {
        long size = 0;
        final Map<String, Long> logLevelCounts = new HashMap<>();
        final Set<String> uniqueUuids = new HashSet<>();
        LocalDateTime earliestTime = LocalDateTime.MAX;
        LocalDateTime latestTime = LocalDateTime.MIN;
        
        public void accumulate(LogEntry entry) {
            this.size++;
            this.logLevelCounts.merge(entry.logLevel().name(), 1L, Long::sum);
            this.uniqueUuids.add(entry.uuid());
            if(entry.timestamp().isBefore(this.earliestTime)) this.earliestTime = entry.timestamp();
            if(entry.timestamp().isAfter(this.latestTime)) this.latestTime = entry.timestamp();
        }
        
        public AnalysisAccumulator combine(AnalysisAccumulator other) {
            this.size += other.size;
            other.logLevelCounts.forEach((k, v) -> this.logLevelCounts.merge(k, v, Long::sum));
            this.uniqueUuids.addAll(other.uniqueUuids);
            if(other.earliestTime.isBefore(this.earliestTime)) this.earliestTime = other.earliestTime;
            if(other.latestTime.isAfter(this.latestTime)) this.latestTime = other.latestTime;
            return this;
        }
        
    }
}
