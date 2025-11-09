package com.logprocessor.usecase.log.port.out;

import com.logprocessor.entity.bo.AnalysisResult;

import java.io.IOException;
import java.util.Optional;
import java.util.stream.Stream;

public interface CacheRepository {

    /**
    *
    * @param filePath the absolute path of file
    * @param currentLastModifiedTime time
    * @return Optional<AnalysisResult>
    * @throws java.io.IOException if any IO error
    */
    Optional<AnalysisResult> getCachedResult(String filePath, long currentLastModifiedTime) throws IOException;

    /**
     *
     * @param filePath the absolute path of file
     * @param result the AnalysisResult write into cached
     */
    void saveResultToCache(String filePath, long lastModifiedTime, AnalysisResult result);

    /**
     *
     */
    Stream<String> clearExpireCache();

}
