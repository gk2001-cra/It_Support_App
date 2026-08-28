package com.thinkingabsolute.thinkingabsolute_support_api.Dto;

public class AdminDashboardResponse {

    private long totalUsers;
    private long totalTickets;
    private long openTickets;
    private long inProgressTickets;
    private long resolvedTickets;
    private long closedTickets;

    public AdminDashboardResponse(
            long totalUsers,
            long totalTickets,
            long openTickets,
            long inProgressTickets,
            long resolvedTickets,
            long closedTickets) {

        this.totalUsers = totalUsers;
        this.totalTickets = totalTickets;
        this.openTickets = openTickets;
        this.inProgressTickets = inProgressTickets;
        this.resolvedTickets = resolvedTickets;
        this.closedTickets = closedTickets;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public long getTotalTickets() {
        return totalTickets;
    }

    public long getOpenTickets() {
        return openTickets;
    }

    public long getInProgressTickets() {
        return inProgressTickets;
    }

    public long getResolvedTickets() {
        return resolvedTickets;
    }

    public long getClosedTickets() {
        return closedTickets;
    }
}