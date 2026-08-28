package com.thinkingabsolute.thinkingabsolute_support_api.Dto;

import com.thinkingabsolute.thinkingabsolute_support_api.Entity.User;

public class AdminUserResponse {

    private Long id;
    private String name;
    private String email;
    private String mobileNumber;
    private boolean active;
    private String role;


    // ============================================================
    // CONSTRUCTOR
    // ============================================================

    public AdminUserResponse(User user) {

        this.id = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
        this.mobileNumber = user.getMobileNumber();
        this.active = user.isActive();

        this.role = user.getRole() != null
                ? user.getRole().name()
                : null;
    }


    // ============================================================
    // GETTERS
    // ============================================================

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public boolean isActive() {
        return active;
    }

    public String getRole() {
        return role;
    }
}
