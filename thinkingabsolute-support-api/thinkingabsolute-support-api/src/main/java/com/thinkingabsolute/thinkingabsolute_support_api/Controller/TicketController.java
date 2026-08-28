package com.thinkingabsolute.thinkingabsolute_support_api.Controller;

import com.thinkingabsolute.thinkingabsolute_support_api.Entity.Ticket;
import com.thinkingabsolute.thinkingabsolute_support_api.Service.TicketService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }


    // =========================================================
    // CREATE TICKET
    // =========================================================

    @PostMapping
    public ResponseEntity<Ticket> createTicket(
            @RequestBody Ticket ticket,
            Authentication authentication) {

        String email = authentication.getName();

        Ticket savedTicket =
                ticketService.saveTicket(
                        ticket,
                        email
                );

        return new ResponseEntity<>(
                savedTicket,
                HttpStatus.CREATED
        );
    }


    // =========================================================
    // GET MY TICKETS
    // =========================================================

    @GetMapping("/my")
    public ResponseEntity<List<Ticket>> getMyTickets(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                ticketService.getUserTickets(email)
        );
    }


    // =========================================================
    // GET ALL TICKETS
    // =========================================================

    @GetMapping
    public ResponseEntity<List<Ticket>> getAllTickets() {

        /*
         * IMPORTANT:
         *
         * This currently returns ALL tickets.
         *
         * Later we should protect this endpoint so only
         * ADMIN/SUPPORT users can access it.
         */

        return ResponseEntity.ok(
                ticketService.getAllTickets()
        );
    }


    // =========================================================
    // GET TICKET BY ID
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicketById(
            @PathVariable Long id,
            Authentication authentication) {

        String email = authentication.getName();

        Ticket ticket =
                ticketService.getTicketById(
                        id,
                        email
                );

        if (ticket == null) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity.ok(ticket);
    }


    // =========================================================
    // UPDATE TICKET
    // =========================================================

    @PutMapping("/{id}")
    public ResponseEntity<Ticket> updateTicket(
            @PathVariable Long id,
            @RequestBody Ticket ticket,
            Authentication authentication) {

        String email = authentication.getName();

        Ticket updated =
                ticketService.updateTicket(
                        id,
                        ticket,
                        email
                );

        if (updated == null) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity.ok(updated);
    }


    // =========================================================
    // DELETE TICKET
    // =========================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTicket(
            @PathVariable Long id,
            Authentication authentication) {

        String email = authentication.getName();

        boolean deleted =
                ticketService.deleteTicket(
                        id,
                        email
                );

        if (!deleted) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity.ok(
                "Ticket Deleted Successfully"
        );
    }
}