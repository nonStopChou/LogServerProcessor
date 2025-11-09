package com.logprocessor.adapter.repository;

import com.logprocessor.usecase.log.port.out.FileRepository;
import com.logprocessor.entity.LogLevel;
import com.logprocessor.entity.bo.LogEntry;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;


@Component
@Slf4j
public class LocalFileRepository implements FileRepository {

    //2025-11-02 10:00:01, INFO, asdfawe-werqwe-rwerwerwer, message
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Stream<LogEntry> parseLogFile(String filePath) throws IOException {
        try {
            Stream<String> lineStream = Files.lines(Paths.get(filePath));
            return lineStream.filter(line -> line.contains(","))
                    .map(line -> {
                        List<String> seperateList = List.of(StringUtils.split(line, ","));
                        return convertToLogEntry(seperateList);
                    })
                    .filter(Optional::isPresent)
                    .map(Optional::get);
        } catch (IOException e) {
            log.error("Exception Occurred when reading file.", e);
            throw e;
        }
    }

    @Override
    public long getLastModifiedTime(String filePath) throws FileNotFoundException, IOException {
        return Files.getLastModifiedTime(Paths.get(filePath)).toMillis();
    }


    @Override
    public List<String> listFilesInFolder(String folderPath) throws IOException {

        Path dirPath = Paths.get(folderPath);

        if(!Files.isDirectory(dirPath)) {
            return new ArrayList<>();
        }

        try (Stream<Path> pathStream = Files.list(dirPath)) {
            return pathStream
                    .filter(Files::isRegularFile)
                    .map(Path::getFileName)
                    .map(Path::toString)
                    .filter(string -> string.toLowerCase().endsWith(".log"))
                    .toList();
        }
    }

    
    private LocalDateTime parsingTimestamp(String msg) {
        return LocalDateTime.parse(msg, FORMATTER);
    }

    private Optional<LogEntry> convertToLogEntry(List<String> seperateList) {
        if(seperateList.size() < 3) {
            return Optional.empty();
        }
        try {
            LocalDateTime timestamp = parsingTimestamp(seperateList.get(0).strip());
            var logLevelStr = seperateList.get(1).strip().toUpperCase();
            LogLevel logLevel = switch (logLevelStr) {
                case "INFO": yield LogLevel.INFO;
                case "WARN": yield LogLevel.WARN;
                case "DEBUG": yield LogLevel.DEBUG;
                case "ERROR": yield LogLevel.ERROR;
                default:
                    yield LogLevel.UNKNOWN;
            };
            var uuid = seperateList.get(2).strip();
            var message =  StringUtils.join(seperateList.subList(3, seperateList.size()), ", ");
            return Optional.of(new LogEntry(timestamp, logLevel, uuid, message));
        } catch (DateTimeParseException ex) {
            return Optional.empty();
        }
    }

}
