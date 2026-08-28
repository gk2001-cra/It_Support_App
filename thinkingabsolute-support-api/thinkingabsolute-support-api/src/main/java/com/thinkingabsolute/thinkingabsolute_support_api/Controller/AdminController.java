package com.thinkingabsolute.thinkingabsolute_support_api.Controller;

import com.thinkingabsolute.thinkingabsolute_support_api.Dto.*;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.Ticket;
import com.thinkingabsolute.thinkingabsolute_support_api.Repository.TicketRepository;
import com.thinkingabsolute.thinkingabsolute_support_api.Repository.UserRepository;
import com.thinkingabsolute.thinkingabsolute_support_api.Service.AdminService;
import com.thinkingabsolute.thinkingabsolute_support_api.Dto.UpdateTicketRequest;
import com.thinkingabsolute.thinkingabsolute_support_api.Dto.CreateTicketRequest;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public AdminController(
            AdminService adminService,
            UserRepository userRepository,
            TicketRepository ticketRepository) {

        this.adminService = adminService;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    // =========================================================
    // ADMIN DASHBOARD
    // =========================================================

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminDashboardResponse> getDashboard() {

        return ResponseEntity.ok(
                adminService.getDashboard()
        );
    }

    // =========================================================
    // GET ALL USERS
    // =========================================================

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {

        List<AdminUserResponse> users =
                userRepository.findAll()
                        .stream()
                        .map(AdminUserResponse::new)
                        .toList();

        return ResponseEntity.ok(users);
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminUserResponse> createUser(
            @RequestBody CreateUserRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(adminService.createUser(request));
    }

    // =========================================================
    // GET USER BY ID
    // =========================================================

    @GetMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminUserResponse> getUserById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                adminService.getUserById(id)
        );
    }

    // =========================================================
    // ACTIVATE / DEACTIVATE USER
    // =========================================================

    @PatchMapping("/users/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminUserResponse> updateUserStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        return ResponseEntity.ok(
                adminService.updateUserStatus(id, active)
        );
    }

    // =========================================================
    // UPDATE USER
    // =========================================================

    @PutMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminUserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request) {

        return ResponseEntity.ok(
                adminService.updateUser(id, request)
        );
    }

    // =========================================================
    // DELETE USER
    // =========================================================

    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteUser(
            @PathVariable Long id) {

        adminService.deleteUser(id);

        return ResponseEntity.ok(
                "User deleted successfully"
        );
    }

    // =========================================================
    // GET ALL TICKETS
    // =========================================================

    @GetMapping("/tickets")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Ticket>> getAllTickets() {

        return ResponseEntity.ok(
                ticketRepository.findAll()
        );
    }

    // =========================================================
    // GET TICKET BY ID
    // =========================================================

    @GetMapping("/tickets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Ticket> getTicketById(
            @PathVariable Long id) {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Ticket not found with id: " + id
                        )
                );

        return ResponseEntity.ok(ticket);
    }

    // =========================================================
    // CREATE TICKET
    // =========================================================

    @PostMapping("/tickets")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Ticket> createTicket(
            @RequestBody CreateTicketRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(adminService.createTicket(request));
    }

    // =========================================================
    // UPDATE TICKET
    // =========================================================

    @PutMapping("/tickets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Ticket> updateTicket(
            @PathVariable Long id,
            @RequestBody UpdateTicketRequest request) {

        return ResponseEntity.ok(
                adminService.updateTicket(id, request)
        );
    }

    // =========================================================
    // DELETE TICKET
    // =========================================================

    @DeleteMapping("/tickets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteTicket(
            @PathVariable Long id) {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Ticket not found with id: " + id
                        )
                );

        ticketRepository.delete(ticket);

        return ResponseEntity.ok(
                "Ticket deleted successfully"
        );
    }
}