package com.logprocessor.adapter.repository;

import com.logprocessor.entity.bo.AnalysisResult;
import com.logprocessor.entity.bo.CacheValueRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import com.logprocessor.usecase.log.port.out.CacheRepository;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@Slf4j
@Component
public class InMemoryCacheRepository implements CacheRepository {
    private static final long ONE_MIN = 60;
    private final ConcurrentHashMap<String, CacheValueRecord> cache =new ConcurrentHashMap<>();

    @Override
    public Optional<AnalysisResult> getCachedResult(String filePath, long currentLastModifiedTime) throws IOException {
        CacheValueRecord cacheValueRecord = cache.getOrDefault(filePath, null);
        if(Objects.isNull(cacheValueRecord)) {
            return Optional.empty();
        }
        log.info("LastModifiedTime : {}, CurrentModifiedTime : {} for file : {}", cacheValueRecord.lastModifiedTime(), currentLastModifiedTime, filePath);
        if(!Objects.equals(cacheValueRecord.lastModifiedTime(), currentLastModifiedTime)){
            cache.remove(filePath, cacheValueRecord);
            return Optional.empty();
        }
        return Optional.of(cacheValueRecord.analysisResult());
    }

    @Override
    public void saveResultToCache(String filePath, long lastModifiedTime, AnalysisResult result) {
        log.info("LastModifiedTime : {}", lastModifiedTime);
        cache.put(filePath, new CacheValueRecord(result, lastModifiedTime, Instant.now().toEpochMilli()));
    }

    @Override
    public Stream<String> clearExpireCache() {
        return cache.entrySet().stream()
                .filter(entry -> isCacheExpired(entry.getValue().cacheAt()))
                .flatMap(entry -> {
                    String key = entry.getKey();
                    CacheValueRecord value = entry.getValue();
                    boolean removed = cache.remove(key, value);
                    return removed ? Stream.of(key) : Stream.empty();
                });
    }

    private boolean isCacheExpired(long cacheAt) {
        return Duration.between(Instant.ofEpochMilli(cacheAt), Instant.now()).getSeconds() > ONE_MIN * 5;
    }

}

