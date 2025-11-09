package com.logprocessor.usecase.log.port.out;

import com.logprocessor.entity.bo.LogEntry;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

public interface FileRepository {

    /**
     * 讀取並解析指定路徑的日誌文件，將其內容轉換為結構化的 LogEntry 列表。
     * * @param filePath 要處理的日誌文件的完整路徑。
     * @return 包含所有成功解析的 LogEntry 對象的列表。
     * @throws FileNotFoundException 如果文件路徑無效或文件不存在。
     * @throws IOException 如果讀取文件時發生 I/O 錯誤。
     */
    Stream<LogEntry> parseLogFile(String filePath) throws FileNotFoundException, IOException;

    /**
     * 【可選，但建議】獲取指定文件的最後修改時間，用於快取失效檢查 (PBI 3.3)。
     * * @param filePath 文件路徑。
     * @return 文件的最後修改時間戳 (毫秒)。
     * @throws FileNotFoundException 如果文件路徑無效或文件不存在。
     * @throws IOException 如果獲取文件屬性時發生錯誤。
     */
    long getLastModifiedTime(String filePath) throws FileNotFoundException, IOException;

    
    List<String> listFilesInFolder(String filePath) throws IOException;
}
