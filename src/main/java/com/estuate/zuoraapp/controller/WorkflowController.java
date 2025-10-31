package com.estuate.zuoraapp.controller;

import com.estuate.zuoraapp.dto.*;
import com.estuate.zuoraapp.service.ZuoraWorkflowService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final ZuoraWorkflowService service;

    public WorkflowController(ZuoraWorkflowService service) {
        this.service = service;
    }

    @GetMapping("/pending")
    public List<WorkflowDto> pending(@RequestParam(defaultValue = "20") int limit,
                                     @RequestParam(defaultValue = "0") int offset) {
        return service.getPendingWorkflows();
    }

    @GetMapping("/{taskId}")
    public WorkflowDetailDto getDetails(@PathVariable String taskId) {
        return service.getWorkflowById(taskId);
    }

    @PostMapping("/{taskId}/approve")
    public Map<String, Object> approve(@PathVariable String taskId, @RequestBody Map<String, String> body) {
        return service.approve(taskId, body.getOrDefault("comment", ""));
    }

    @PostMapping("/{taskId}/reject")
    public Map<String, Object> reject(@PathVariable String taskId, @RequestBody Map<String, String> body) {
        return service.reject(taskId, body.getOrDefault("comment", ""));
    }
}
