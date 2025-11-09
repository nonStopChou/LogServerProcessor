package com.logprocessor.usecase.log.dto;

import com.logprocessor.entity.bo.AnalysisResult;

import java.util.List;

public record AnalyzeLogAndPushCommandOutput(List<AnalysisResult> results) {
}
