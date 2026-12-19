package org.example.logmanagement.Controller;


import jakarta.websocket.server.PathParam;
import org.example.logmanagement.Service.LogsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/")
public class LogsController {

    @Autowired
    private LogsService logsService;
    @Autowired
    ObjectMapper objectMapper;

    @PostMapping("/log")
    public ResponseEntity<String> GettingLogs(@RequestBody JsonNode jsonNode){
        String time= LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String log = objectMapper.writeValueAsString(jsonNode);
        return logsService.LogsIntoFile(jsonNode,log,time);
    }

    @GetMapping("/log/{date}")
    public ResponseEntity<List<JsonNode>> GetLogs(@PathVariable String date){
        return logsService.FetchLogs(date);
    }
}
