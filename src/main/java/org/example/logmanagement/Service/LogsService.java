package org.example.logmanagement.Service;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Stream;

@Service
public class LogsService {

    @Autowired
    ObjectMapper objectMapper;
    public ResponseEntity<String> LogsIntoFile(String json, String time){
        try {
            Files.createDirectories(Path.of("StoredLogs/"+time+".log").getParent());
            Files.writeString(Path.of("StoredLogs/"+time+".log"),json +System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
            return ResponseEntity.ok("Logs Saved Successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(e.toString());
        }
    }

    public ResponseEntity<List<JsonNode>> FetchLogs(String date){
        List<JsonNode> data;
        try {
            Stream<String> lines= Files.lines(Path.of("StoredLogs/" + date+".log"));
                data=lines.map(line->{
                    try {
                        return objectMapper.readTree(line);
                    }catch(Exception e){
                        throw new RuntimeException(e);
                    }
                }).toList();
                return ResponseEntity.status(HttpStatus.FOUND).body(data);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
