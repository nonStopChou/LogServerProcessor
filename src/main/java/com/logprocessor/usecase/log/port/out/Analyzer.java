package com.logprocessor.usecase.log.port.out;

import com.logprocessor.entity.bo.AnalysisResult;
import com.logprocessor.entity.bo.LogEntry;

import java.util.stream.Stream;

public interface Analyzer {
    /**
     * 對給定的 LogEntry 列表執行核心統計分析。
     * @param filePath 正在分析的日誌文件名（用於結果標記）。
     * @param entries 從文件中解析出的 LogEntry 列表。
     * @return 包含所有計算出指標的 AnalysisResult 對象。
     */
    AnalysisResult analyze(String filePath, Stream<LogEntry> entries) ;
}
