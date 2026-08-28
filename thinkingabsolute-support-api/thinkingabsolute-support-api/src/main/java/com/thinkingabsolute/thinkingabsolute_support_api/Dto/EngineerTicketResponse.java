package com.thinkingabsolute.thinkingabsolute_support_api.Dto;

import com.thinkingabsolute.thinkingabsolute_support_api.Entity.Ticket;

public class EngineerTicketResponse {

    private Long id;
    private String subject;
    private String category;
    private String priority;
    private String description;
    private String status;

    private Long userId;
    private String userName;
    private String userEmail;
    private String userMobileNumber;

    private Long assignedEngineerId;
    private String assignedEngineerName;
    private String assignedEngineerEmail;

    public EngineerTicketResponse(Ticket ticket) {

        this.id = ticket.getId();
        this.subject = ticket.getSubject();
        this.category = ticket.getCategory();
        this.priority = ticket.getPriority();
        this.description = ticket.getDescription();
        this.status = ticket.getStatus();

        // Ticket creator
        if (ticket.getUser() != null) {

            this.userId = ticket.getUser().getId();
            this.userName = ticket.getUser().getName();
            this.userEmail = ticket.getUser().getEmail();
            this.userMobileNumber =
                    ticket.getUser().getMobileNumber();
        }

        // Assigned engineer
        if (ticket.getAssignedEngineer() != null) {

            this.assignedEngineerId =
                    ticket.getAssignedEngineer().getId();

            this.assignedEngineerName =
                    ticket.getAssignedEngineer().getName();

            this.assignedEngineerEmail =
                    ticket.getAssignedEngineer().getEmail();
        }
    }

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

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getUserMobileNumber() {
        return userMobileNumber;
    }

    public Long getAssignedEngineerId() {
        return assignedEngineerId;
    }

    public String getAssignedEngineerName() {
        return assignedEngineerName;
    }

    public String getAssignedEngineerEmail() {
        return assignedEngineerEmail;
    }
}