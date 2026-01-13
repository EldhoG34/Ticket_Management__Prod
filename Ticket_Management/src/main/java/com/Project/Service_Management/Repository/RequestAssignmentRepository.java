package com.Project.Service_Management.Repository;

import com.Project.Service_Management.Entity.RequestAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RequestAssignmentRepository extends JpaRepository<RequestAssignment,Integer> {
}
