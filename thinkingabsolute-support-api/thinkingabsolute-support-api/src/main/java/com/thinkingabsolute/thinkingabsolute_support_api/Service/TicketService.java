package com.thinkingabsolute.thinkingabsolute_support_api.Service;

import com.thinkingabsolute.thinkingabsolute_support_api.Entity.Ticket;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.User;
import com.thinkingabsolute.thinkingabsolute_support_api.Repository.TicketRepository;
import com.thinkingabsolute.thinkingabsolute_support_api.Repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;


    public TicketService(
            TicketRepository ticketRepository,
            UserRepository userRepository) {

        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }


    // =========================================================
    // CREATE TICKET
    // =========================================================

    public Ticket saveTicket(
            Ticket ticket,
            String email) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        // Attach logged-in user
        ticket.setUser(user);

        // New tickets always start as Open
        ticket.setStatus("Open");

        return ticketRepository.save(ticket);
    }


    // =========================================================
    // GET ALL TICKETS
    // =========================================================

    public List<Ticket> getAllTickets() {

        return ticketRepository.findAll();
    }


    // =========================================================
    // GET LOGGED-IN USER TICKETS
    // =========================================================

    public List<Ticket> getUserTickets(
            String email) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        return ticketRepository.findByUser(user);
    }


    // =========================================================
    // GET TICKET BY ID
    // ONLY OWNER CAN ACCESS
    // =========================================================

    public Ticket getTicketById(
            Long id,
            String email) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        return ticketRepository
                .findById(id)
                .filter(ticket ->
                        ticket.getUser() != null
                                &&
                                ticket.getUser()
                                        .getId()
                                        .equals(user.getId())
                )
                .orElse(null);
    }


    // =========================================================
    // UPDATE TICKET
    // ONLY OWNER CAN UPDATE
    // =========================================================

    public Ticket updateTicket(
            Long id,
            Ticket ticket,
            String email) {

        Ticket existingTicket =
                getTicketById(id, email);

        if (existingTicket == null) {
            return null;
        }

        existingTicket.setSubject(
                ticket.getSubject()
        );

        existingTicket.setCategory(
                ticket.getCategory()
        );

        existingTicket.setPriority(
                ticket.getPriority()
        );

        existingTicket.setDescription(
                ticket.getDescription()
        );

        /*
         * Don't allow normal users to arbitrarily change
         * ticket status.
         *
         * Keep existing status.
         *
         * Later ADMIN/SUPPORT can change status.
         */

        return ticketRepository.save(existingTicket);
    }


    // =========================================================
    // DELETE TICKET
    // ONLY OWNER CAN DELETE
    // =========================================================

    public boolean deleteTicket(
            Long id,
            String email) {

        Ticket ticket =
                getTicketById(id, email);

        if (ticket == null) {
            return false;
        }

        ticketRepository.delete(ticket);

        return true;
    }
}