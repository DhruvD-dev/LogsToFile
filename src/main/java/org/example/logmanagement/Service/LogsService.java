package org.example.logmanagement.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;


@Service
public class LogsService {

    private final HashMap<String,List<JsonNode>> Cache=new HashMap<>();

    @Autowired
    ObjectMapper objectMapper;
    public ResponseEntity<String> LogsIntoFile(JsonNode jsonNode,String json, String time){
        try {
            Files.createDirectories(Path.of("StoredLogs/"+time+".log").getParent());
            Files.writeString(Path.of("StoredLogs/"+time+".log"),json +System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
            synchronized (Cache) {
                Cache.putIfAbsent(time, new ArrayList<>());
                Cache.get(time).add(jsonNode);
                if (Cache.size() > 5) {
                    String oldest = Collections.min(Cache.keySet());
                    Cache.remove(oldest);
                }
            }
            return ResponseEntity.ok("Logs Saved Successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(e.toString());
        }
    }

    public ResponseEntity<List<JsonNode>> FetchLogs(String date){
        synchronized (Cache) {
            if (Cache.containsKey(date)) {
                return ResponseEntity.ok(Cache.get(date));
            }
        }
        List<JsonNode> data;
        try(Stream<String> lines= Files.lines(Path.of("StoredLogs/" + date+".log"))) {
                data=lines.map(line->{
                    try {
                        return objectMapper.readTree(line);
                    }catch(Exception e){
                        throw new RuntimeException(e);
                    }
                }).toList();
                return ResponseEntity.status(HttpStatus.OK).body(data);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    public ResponseEntity<List<JsonNode>> FetchMultipleLogs(LocalDate start, LocalDate end){
        List<JsonNode> logs=new ArrayList<>();
        while(!start.isAfter(end)){
            ResponseEntity<List<JsonNode>> responseEntity=this.FetchLogs(start.toString());
            HttpStatusCode http=responseEntity.getStatusCode();
            if(http==HttpStatus.OK) {
                logs.addAll(responseEntity.getBody());
            }
            start = start.plusDays(1);
        }
        return ResponseEntity.ok(logs);
    }
}
