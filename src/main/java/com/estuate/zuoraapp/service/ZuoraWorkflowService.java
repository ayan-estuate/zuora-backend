package com.estuate.zuoraapp.service;

import com.estuate.zuoraapp.client.ZuoraClient;
import com.estuate.zuoraapp.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ZuoraWorkflowService {
    private final ZuoraClient zuoraClient;

    public List<WorkflowDto> getPendingWorkflows() {
        return zuoraClient.getPendingWorkflows();
    }

    public WorkflowDetailDto getWorkflowById(String id) {
        return zuoraClient.getWorkflowById(id);
    }

    public Map<String, Object> approve(String id, String comment) {
        return zuoraClient.approveWorkflow(id, comment);
    }

    public Map<String, Object> reject(String id, String comment) {
        return zuoraClient.rejectWorkflow(id, comment);
    }
}
