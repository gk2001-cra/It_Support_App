package com.thinkingabsolute.thinkingabsolute_support_api.Repository;

import com.thinkingabsolute.thinkingabsolute_support_api.Entity.Ticket;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // ============================================================
    // USER TICKETS
    // ============================================================

    List<Ticket> findByUser(User user);

    List<Ticket> findByUserId(Long userId);


    // ============================================================
    // TICKET COUNTS
    // ============================================================

    long countByStatus(String status);

    long countByCategory(String category);


    // ============================================================
    // ENGINEER TICKETS
    // ============================================================

    // Get all tickets which are not assigned to any engineer
    List<Ticket> findByAssignedEngineerIsNull();

    // Get tickets assigned to a specific engineer
    List<Ticket> findByAssignedEngineer(User engineer);

    // Get tickets assigned to engineer by ID
    List<Ticket> findByAssignedEngineerId(Long engineerId);


    // ============================================================
    // ENGINEER + STATUS
    // ============================================================

    List<Ticket> findByAssignedEngineerAndStatus(
            User engineer,
            String status
    );


    // ============================================================
    // PENDING TICKETS
    // ============================================================

    List<Ticket> findByStatusAndAssignedEngineerIsNull(
            String status
    );
}