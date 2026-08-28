package com.thinkingabsolute.thinkingabsolute_support_api.Dto;

import com.thinkingabsolute.thinkingabsolute_support_api.Dto.AdminUserResponse;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.Ticket;

public class TicketResponse {

    private Long id;
    private String subject;
    private String category;
    private String priority;
    private String description;
    private String status;

    private AdminUserResponse user;
    private AdminUserResponse assignedEngineer;


    // ============================================================
    // CONSTRUCTOR
    // ============================================================

    public TicketResponse(Ticket ticket) {

        this.id = ticket.getId();
        this.subject = ticket.getSubject();
        this.category = ticket.getCategory();
        this.priority = ticket.getPriority();
        this.description = ticket.getDescription();
        this.status = ticket.getStatus();


        // ========================================================
        // TICKET CREATOR
        // ========================================================

        if (ticket.getUser() != null) {

            this.user =
                    new AdminUserResponse(
                            ticket.getUser()
                    );
        }


        // ========================================================
        // ASSIGNED ENGINEER
        // ========================================================

        if (ticket.getAssignedEngineer() != null) {

            this.assignedEngineer =
                    new AdminUserResponse(
                            ticket.getAssignedEngineer()
                    );
        }
    }


    // ============================================================
    // GETTERS
    // ============================================================

    public Long getId() {
        return id;
    }

    public String getSubject() {
        return subject;
    }

    public String getCategory() {
        return category;
    }

    public String getPriority() {
        return priority;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public AdminUserResponse getUser() {
        return user;
    }

    public AdminUserResponse getAssignedEngineer() {
        return assignedEngineer;
    }
}

