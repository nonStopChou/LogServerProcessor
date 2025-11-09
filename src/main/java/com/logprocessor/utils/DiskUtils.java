package com.logprocessor.utils;

import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Paths;

@Slf4j
public class DiskUtils {

    private static final String LOG_RESOURCE_FOLDER_NAME = "logs";
    private static final long MEGA_BYTE = 1024L * 1024L;

    public static void printMemoryUsage() {
        // 獲取當前的 Runtime 實例
        Runtime runtime = Runtime.getRuntime();

        // 總記憶體：JVM 分配給 Java Heap 的總大小
        long totalMemory = runtime.totalMemory();

        // 釋放記憶體：JVM Heap 中當前可用的空閒記憶體
        long freeMemory = runtime.freeMemory();

        // 已用記憶體：總記憶體 - 釋放記憶體
        long usedMemory = totalMemory - freeMemory;

        // 最大記憶體：JVM 能夠分配給 Heap 的最大限制 (啟動參數 -Xmx 設定)
        long maxMemory = runtime.maxMemory();

        System.out.println("--- JVM Memory Usage (MB) ---");
        System.out.printf("Total Heap Allocated: %.2f MB\n", (double) totalMemory / MEGA_BYTE);
        System.out.printf("Used Heap Memory:     %.2f MB\n", (double) usedMemory / MEGA_BYTE);
        System.out.printf("Free Heap Memory:     %.2f MB\n", (double) freeMemory / MEGA_BYTE);
        System.out.printf("Maximum Heap Limit:   %.2f MB\n", (double) maxMemory / MEGA_BYTE);
        System.out.println("-----------------------------");
    }


    public static String getLogDirectoryPath() {
        try {
            var classLoader = Thread.currentThread().getContextClassLoader();
            var url = classLoader.getResource(LOG_RESOURCE_FOLDER_NAME);
            if(url == null) {
                log.error("Resource folder '{}' not found in classpath. Please ensure files are under src/main/resources/logs.", LOG_RESOURCE_FOLDER_NAME);
                // 如果找不到，返回相對名稱，這可能會在後續的文件操作中拋出異常。
                return LOG_RESOURCE_FOLDER_NAME;
            }
            URI uri = url.toURI();
            return Paths.get(uri).toAbsolutePath().toString();
        } catch (URISyntaxException e) {
            log.error("Error converting resource URL to URI.", e);
            return LOG_RESOURCE_FOLDER_NAME;
        }
    }
}
