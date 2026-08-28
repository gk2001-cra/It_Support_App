package com.thinkingabsolute.thinkingabsolute_support_api.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String subject;

    private String category;

    private String priority;

    @Column(length = 2000)
    private String description;

    private String status;

    // =========================
    // USER WHO CREATED TICKET
    // =========================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // =========================
    // ENGINEER ASSIGNED TO TICKET
    // =========================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_engineer_id")
    private User assignedEngineer;

    // =========================
    // CONSTRUCTORS
    // =========================

    public Ticket() {
    }

    public Ticket(
            Long id,
            String subject,
            String category,
            String priority,
            String description,
            String status,
            User user,
            User assignedEngineer) {

        this.id = id;
        this.subject = subject;
        this.category = category;
        this.priority = priority;
        this.description = description;
        this.status = status;
        this.user = user;
        this.assignedEngineer = assignedEngineer;
    }

    // =========================
    // GETTERS
    // =========================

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

    public User getUser() {
        return user;
    }

    public User getAssignedEngineer() {
        return assignedEngineer;
    }

    // =========================
    // SETTERS
    // =========================

    public void setId(Long id) {
        this.id = id;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setAssignedEngineer(User assignedEngineer) {
        this.assignedEngineer = assignedEngineer;
    }
}