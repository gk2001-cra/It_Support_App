package com.thinkingabsolute.thinkingabsolute_support_api.Service;

import com.thinkingabsolute.thinkingabsolute_support_api.Entity.Ticket;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.User;
import com.thinkingabsolute.thinkingabsolute_support_api.Repository.TicketRepository;
import com.thinkingabsolute.thinkingabsolute_support_api.Repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EngineerTicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public EngineerTicketService(
            TicketRepository ticketRepository,
            UserRepository userRepository) {

        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }


    // ============================================================
    // GET ENGINEER BY EMAIL
    // ============================================================

    private User getEngineer(String email) {

        User engineer = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Engineer not found")
                );

        // Check role
        if (engineer.getRole() == null ||
                !engineer.getRole().name().equals("ENGINEER")) {

            throw new RuntimeException(
                    "Access denied. Engineer account required."
            );
        }

        // Check active status
        if (!engineer.isActive()) {

            throw new RuntimeException(
                    "Engineer account is inactive."
            );
        }

        return engineer;
    }


    // ============================================================
    // GET ALL PENDING / UNASSIGNED TICKETS
    // ============================================================

    public List<Ticket> getPendingTickets() {

        return ticketRepository.findByAssignedEngineerIsNull();
    }


    // ============================================================
    // GET TICKETS ASSIGNED TO LOGGED-IN ENGINEER
    // ============================================================

    public List<Ticket> getMyTickets(String email) {

        User engineer = getEngineer(email);

        return ticketRepository.findByAssignedEngineer(engineer);
    }


    // ============================================================
    // GET MY TICKETS BY STATUS
    // ============================================================

    public List<Ticket> getMyTicketsByStatus(
            String email,
            String status) {

        User engineer = getEngineer(email);

        return ticketRepository
                .findByAssignedEngineerAndStatus(
                        engineer,
                        status
                );
    }


    // ============================================================
    // GET TICKET BY ID
    //
    // ENGINEER CAN VIEW:
    //
    // 1. UNASSIGNED TICKETS
    // 2. TICKETS ASSIGNED TO HIMSELF
    //
    // ============================================================

    public Ticket getTicketById(
            Long id,
            String email) {

        User engineer = getEngineer(email);

        Ticket ticket = ticketRepository
                .findById(id)
                .orElse(null);

        if (ticket == null) {
            return null;
        }


        // --------------------------------------------------------
        // TICKET IS UNASSIGNED
        // --------------------------------------------------------

        if (ticket.getAssignedEngineer() == null) {
            return ticket;
        }


        // --------------------------------------------------------
        // TICKET IS ASSIGNED TO CURRENT ENGINEER
        // --------------------------------------------------------

        if (ticket.getAssignedEngineer()
                .getId()
                .equals(engineer.getId())) {

            return ticket;
        }


        // --------------------------------------------------------
        // TICKET IS ASSIGNED TO ANOTHER ENGINEER
        // --------------------------------------------------------

        return null;
    }


    // ============================================================
    // ASSIGN TICKET TO LOGGED-IN ENGINEER
    // ============================================================

    public Ticket assignTicket(
            Long id,
            String email) {

        User engineer = getEngineer(email);

        Ticket ticket = ticketRepository
                .findById(id)
                .orElse(null);

        if (ticket == null) {
            return null;
        }


        // --------------------------------------------------------
        // CHECK IF ALREADY ASSIGNED
        // --------------------------------------------------------

        if (ticket.getAssignedEngineer() != null) {

            throw new RuntimeException(
                    "Ticket is already assigned to an engineer."
            );
        }


        // --------------------------------------------------------
        // ASSIGN ENGINEER
        // --------------------------------------------------------

        ticket.setAssignedEngineer(engineer);


        // --------------------------------------------------------
        // MOVE STATUS TO IN PROGRESS
        // --------------------------------------------------------

        ticket.setStatus("In Progress");


        return ticketRepository.save(ticket);
    }


    // ============================================================
    // UPDATE TICKET STATUS
    //
    // ONLY ASSIGNED ENGINEER CAN UPDATE
    // ============================================================

    public Ticket updateTicketStatus(
            Long id,
            String status,
            String email) {

        User engineer = getEngineer(email);

        Ticket ticket = ticketRepository
                .findById(id)
                .orElse(null);

        if (ticket == null) {
            return null;
        }


        // --------------------------------------------------------
        // CHECK ASSIGNMENT
        // --------------------------------------------------------

        if (ticket.getAssignedEngineer() == null ||
                !ticket.getAssignedEngineer()
                        .getId()
                        .equals(engineer.getId())) {

            throw new RuntimeException(
                    "You are not assigned to this ticket."
            );
        }


        // --------------------------------------------------------
        // VALIDATE STATUS
        // --------------------------------------------------------

        if (!isValidStatus(status)) {

            throw new RuntimeException(
                    "Invalid ticket status."
            );
        }


        // --------------------------------------------------------
        // UPDATE STATUS
        // --------------------------------------------------------

        ticket.setStatus(status);

        return ticketRepository.save(ticket);
    }


    // ============================================================
    // VALIDATE STATUS
    // ============================================================

    private boolean isValidStatus(String status) {

        if (status == null ||
                status.trim().isEmpty()) {

            return false;
        }

        return status.equalsIgnoreCase("Open")
                || status.equalsIgnoreCase("In Progress")
                || status.equalsIgnoreCase("Resolved")
                || status.equalsIgnoreCase("Closed");
    }
}

