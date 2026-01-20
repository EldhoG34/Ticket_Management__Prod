package com.Project.Service_Management.Repository;

import com.Project.Service_Management.Entity.RequestAssignment;
import com.Project.Service_Management.Entity.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RequestAssignmentRepository extends JpaRepository<RequestAssignment,Integer> {
    List<RequestAssignment> findByAssignedTo(User currentUser, Sort sort);
    // findAll with Sort is inherited from JpaRepository
}
