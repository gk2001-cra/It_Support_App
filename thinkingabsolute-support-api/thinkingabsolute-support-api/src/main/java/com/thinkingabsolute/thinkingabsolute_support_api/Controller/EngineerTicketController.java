package com.thinkingabsolute.thinkingabsolute_support_api.Controller;

import com.thinkingabsolute.thinkingabsolute_support_api.Dto.EngineerTicketResponse;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.Ticket;
import com.thinkingabsolute.thinkingabsolute_support_api.Service.EngineerTicketService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/engineer/tickets")
public class EngineerTicketController {

    private final EngineerTicketService engineerTicketService;

    // ============================================================
    // CONSTRUCTOR
    // ============================================================

    public EngineerTicketController(
            EngineerTicketService engineerTicketService) {

        this.engineerTicketService =
                engineerTicketService;
    }


    // ============================================================
    // GET PENDING TICKETS
    // ============================================================
    //
    // Returns tickets which are not assigned
    // to any engineer.
    //
    // GET /api/engineer/tickets/pending
    //
    // ============================================================

    @GetMapping("/pending")
    public ResponseEntity<?> getPendingTickets() {

        try {

            List<Ticket> tickets =
                    engineerTicketService
                            .getPendingTickets();

            List<EngineerTicketResponse> response =
                    tickets.stream()
                            .map(EngineerTicketResponse::new)
                            .collect(Collectors.toList());

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }


    // ============================================================
    // GET MY TICKETS
    // ============================================================
    //
    // Returns tickets assigned to the logged-in engineer.
    //
    // GET /api/engineer/tickets/my
    //
    // ============================================================

    @GetMapping("/my")
    public ResponseEntity<?> getMyTickets(
            Authentication authentication) {

        try {

            String email =
                    authentication.getName();

            List<Ticket> tickets =
                    engineerTicketService
                            .getMyTickets(email);

            List<EngineerTicketResponse> response =
                    tickets.stream()
                            .map(EngineerTicketResponse::new)
                            .collect(Collectors.toList());

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }


    // ============================================================
    // GET MY TICKETS BY STATUS
    // ============================================================
    //
    // GET /api/engineer/tickets/my/status/{status}
    //
    // Example:
    //
    // GET /api/engineer/tickets/my/status/In%20Progress
    //
    // ============================================================

    @GetMapping("/my/status/{status}")
    public ResponseEntity<?> getMyTicketsByStatus(
            @PathVariable String status,
            Authentication authentication) {

        try {

            String email =
                    authentication.getName();

            List<Ticket> tickets =
                    engineerTicketService
                            .getMyTicketsByStatus(
                                    email,
                                    status
                            );

            List<EngineerTicketResponse> response =
                    tickets.stream()
                            .map(EngineerTicketResponse::new)
                            .collect(Collectors.toList());

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }


    // ============================================================
    // GET SINGLE TICKET
    // ============================================================
    //
    // Engineer can view:
    //
    // 1. Unassigned ticket
    // 2. Ticket assigned to himself
    //
    // GET /api/engineer/tickets/{id}
    //
    // ============================================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getTicketById(
            @PathVariable Long id,
            Authentication authentication) {

        try {

            String email =
                    authentication.getName();

            Ticket ticket =
                    engineerTicketService
                            .getTicketById(
                                    id,
                                    email
                            );

            if (ticket == null) {

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(
                                "Ticket not found or not accessible."
                        );
            }

            return ResponseEntity.ok(
                    new EngineerTicketResponse(ticket)
            );

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }


    // ============================================================
    // ASSIGN TICKET TO MYSELF
    // ============================================================
    //
    // Engineer selects a pending ticket and clicks
    // "Take Ticket".
    //
    // PATCH /api/engineer/tickets/{id}/assign
    //
    // ============================================================

    @PatchMapping("/{id}/assign")
    public ResponseEntity<?> assignTicket(
            @PathVariable Long id,
            Authentication authentication) {

        try {

            String email =
                    authentication.getName();

            Ticket updatedTicket =
                    engineerTicketService
                            .assignTicket(
                                    id,
                                    email
                            );

            if (updatedTicket == null) {

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body("Ticket not found.");
            }

            return ResponseEntity.ok(
                    new EngineerTicketResponse(
                            updatedTicket
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }


    // ============================================================
    // UPDATE TICKET STATUS
    // ============================================================
    //
    // Only the engineer assigned to the ticket can
    // update its status.
    //
    // PATCH /api/engineer/tickets/{id}/status?status=Resolved
    //
    // ============================================================

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateTicketStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {

        try {

            String email =
                    authentication.getName();

            Ticket updatedTicket =
                    engineerTicketService
                            .updateTicketStatus(
                                    id,
                                    status,
                                    email
                            );

            if (updatedTicket == null) {

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body("Ticket not found.");
            }

            return ResponseEntity.ok(
                    new EngineerTicketResponse(
                            updatedTicket
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }
}

