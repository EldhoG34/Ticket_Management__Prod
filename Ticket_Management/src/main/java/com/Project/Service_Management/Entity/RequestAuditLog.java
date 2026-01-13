package com.Project.Service_Management.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "requestauditlog")
public class RequestAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(name = "action")
    private AuditActions action;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status")
    private Status oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status")
    private Status newStatus;

    @Column(name = "changed_At")
    private LocalDateTime changedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "service_id")
    private ServiceRequest serviceRequest;

    @ManyToOne
    @JoinColumn(name = "changed_by")
    private User changedBy;

    public RequestAuditLog(AuditActions action, Status oldStatus, Status newStatus, LocalDateTime changedAt, ServiceRequest serviceRequest, User changedBy) {
        this.action = action;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedAt = changedAt;
        this.serviceRequest = serviceRequest;
        this.changedBy = changedBy;
    }
}
