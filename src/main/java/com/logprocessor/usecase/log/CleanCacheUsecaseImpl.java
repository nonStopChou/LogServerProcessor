package com.logprocessor.usecase.log;

import com.logprocessor.usecase.log.dto.CleanCacheCommandInput;
import com.logprocessor.usecase.log.dto.CleanCacheCommandOutput;
import com.logprocessor.usecase.log.port.in.CleanCacheCommand;
import com.logprocessor.usecase.log.port.out.CacheRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CleanCacheUsecaseImpl implements CleanCacheCommand {
    
    private final CacheRepository cacheRepository;
    
    @Override
    public CleanCacheCommandOutput execute(CleanCacheCommandInput input) {
        cacheRepository.clearExpireCache()
                .forEach(key -> {
                    log.info("Key : {} is expired and removed from cache.", key);
                });
        return new CleanCacheCommandOutput("Normal End");
    }
    
}
