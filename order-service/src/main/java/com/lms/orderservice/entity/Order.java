package com.lms.orderservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    public Order() {}

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String orderId;

    private String userId;

    private Double totalAmount;

    private String status;

    private LocalDateTime createdAt;

    @Transient
    private java.util.List<Long> courseIds;

    @PrePersist
    public void onPrePersist() {
        if (this.orderId == null || this.orderId.isEmpty()) {
            this.orderId = java.util.UUID.randomUUID().toString();
        }
        if (this.createdAt == null) {
            this.createdAt = java.time.LocalDateTime.now();
        }
    }

    // ✅ ADD GETTERS & SETTERS

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public java.util.List<Long> getCourseIds() { return courseIds; }
    public void setCourseIds(java.util.List<Long> courseIds) { this.courseIds = courseIds; }
}
