package com.Project.Service_Management.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@ToString(exclude = "createdBy") // Prevents the infinite loop
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="service_requests")
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String desc;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(name = "priority")
    @Enumerated(EnumType.STRING)
    private Priority priority;

    @Column(name = "created_at")
    private LocalDateTime createdAt=LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt=LocalDateTime.now();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User createdBy;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    @OneToMany(mappedBy = "serviceRequest",cascade = CascadeType.ALL)
    private List<RequestAssignment> assignments=new ArrayList<>();

    @OneToMany(mappedBy = "serviceRequest",cascade = CascadeType.ALL)
    private List<RequestAuditLog> auditLogs=new ArrayList<>();


    public ServiceRequest(String title, String desc, Status status, Priority priority, User createdBy , Category category) {
        this.title = title;
        this.desc = desc;
        this.status = status;
        this.priority = priority;
        this.createdBy = createdBy;
        this.category=category;
    }

    public ServiceRequest(String title, String desc, Status status, Priority priority, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.title = title;
        this.desc = desc;
        this.status = status;
        this.priority = priority;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
