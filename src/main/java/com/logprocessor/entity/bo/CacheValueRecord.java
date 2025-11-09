package com.logprocessor.entity.bo;

public record CacheValueRecord(
        AnalysisResult analysisResult,
        Long lastModifiedTime,
        Long cacheAt) {
}
