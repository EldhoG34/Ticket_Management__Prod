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
@Table(name="requestassignments")
public class RequestAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name="assigned_at")
    private LocalDateTime assignedAt;

     @ManyToOne(fetch = FetchType.EAGER )
     @JoinColumn(name = "service_id",nullable = false)
    private ServiceRequest serviceRequest;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name="assigned_to")
     private User assignedTo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name="assigned_by")
    private User assignedBy;

    public RequestAssignment(LocalDateTime assignedAt,ServiceRequest serviceRequest, User assignedTo, User assignedBy) {
        this.assignedAt = assignedAt;
        this.serviceRequest = serviceRequest;
        this.assignedTo = assignedTo;
        this.assignedBy = assignedBy;
    }

}
