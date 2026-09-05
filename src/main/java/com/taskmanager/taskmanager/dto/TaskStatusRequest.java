package com.taskmanager.taskmanager.dto;

public class TaskStatusRequest {

    private String status;

    public TaskStatusRequest() {
    }

    public TaskStatusRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
