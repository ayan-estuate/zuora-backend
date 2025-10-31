package com.estuate.zuoraapp.dto;

import lombok.Data;

@Data
public class WorkflowDto {
    private String id;
    private String workflowName;
    private String taskType;
    private String requester;
    private String createdAt;
    private String summary;
}
