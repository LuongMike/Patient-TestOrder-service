package com.team4.patientservice.model;

public enum OrderStatus {
    PENDING("Chờ xử lý"),
    COMPLETED("Hoàn thành"),
    REVIEWED("Đã xem xét"),
    AI_REVIEWED("Đã xem xét bởi AI"),
    CANCELLED("Đã hủy");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }}
