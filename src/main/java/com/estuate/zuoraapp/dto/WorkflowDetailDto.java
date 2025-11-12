package com.estuate.zuoraapp.dto;

import lombok.Data;

import java.util.Map;
import java.util.List;

@Data
public class WorkflowDetailDto {
    private String id;
    private String workflowName;
    private Map<String, Object> payload;
    private List<String> attachments;
    private String assignedTo;
    private String status;
    private String createdAt;
}
