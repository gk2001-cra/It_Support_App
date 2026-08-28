package com.thinkingabsolute.thinkingabsolute_support_api.Service;

import com.thinkingabsolute.thinkingabsolute_support_api.Dto.*;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.Role;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.Ticket;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.User;
import com.thinkingabsolute.thinkingabsolute_support_api.Repository.TicketRepository;
import com.thinkingabsolute.thinkingabsolute_support_api.Repository.UserRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AdminService(
            UserRepository userRepository,
            TicketRepository ticketRepository,
            BCryptPasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // =========================================================
    // ADMIN DASHBOARD
    // =========================================================

    public AdminDashboardResponse getDashboard() {

        long totalUsers =
                userRepository.count();

        long totalTickets =
                ticketRepository.count();

        long openTickets =
                ticketRepository.countByStatus("Open");

        long inProgressTickets =
                ticketRepository.countByStatus("In Progress");

        long resolvedTickets =
                ticketRepository.countByStatus("Resolved");

        long closedTickets =
                ticketRepository.countByStatus("Closed");

        return new AdminDashboardResponse(
                totalUsers,
                totalTickets,
                openTickets,
                inProgressTickets,
                resolvedTickets,
                closedTickets
        );
    }

    // =========================================================
    // CREATE USER
    // =========================================================

    public AdminUserResponse createUser(
            CreateUserRequest request) {

        // -----------------------------------------------------
        // VALIDATION
        // -----------------------------------------------------

        if (request.getName() == null ||
                request.getName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Name is required"
            );
        }

        if (request.getEmail() == null ||
                request.getEmail().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        if (request.getMobileNumber() == null ||
                request.getMobileNumber().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Mobile number is required"
            );
        }

        if (request.getPassword() == null ||
                request.getPassword().length() < 6) {

            throw new IllegalArgumentException(
                    "Password must contain at least 6 characters"
            );
        }


        // -----------------------------------------------------
        // NORMALIZE
        // -----------------------------------------------------

        String email =
                request.getEmail()
                        .trim()
                        .toLowerCase();

        String mobileNumber =
                request.getMobileNumber().trim();

        // -----------------------------------------------------
        // DUPLICATE EMAIL
        // -----------------------------------------------------

        if (userRepository.existsByEmail(email)) {

            throw new IllegalArgumentException(
                    "Email already exists"
            );
        }

        // -----------------------------------------------------
        // DUPLICATE MOBILE
        // -----------------------------------------------------

        if (userRepository.existsByMobileNumber(
                mobileNumber)) {

            throw new IllegalArgumentException(
                    "Mobile number already exists"
            );
        }

        // -----------------------------------------------------
        // CREATE USER
        // -----------------------------------------------------

        User user = new User();

        user.setName(
                request.getName().trim()
        );

        user.setEmail(email);

        user.setMobileNumber(mobileNumber);

        // IMPORTANT:
        // Never store plain-text passwords.
        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        // -----------------------------------------------------
        // ROLE
        // -----------------------------------------------------

        Role role = Role.USER;

        if (request.getRole() != null &&
                !request.getRole().trim().isEmpty()) {

            try {

                role = Role.valueOf(
                        request.getRole()
                                .trim()
                                .toUpperCase()
                );

            } catch (IllegalArgumentException e) {

                throw new IllegalArgumentException(
                        "Invalid role"
                );
            }
        }

        user.setRole(role);

        // -----------------------------------------------------
        // ACTIVE
        // -----------------------------------------------------

        user.setActive(true);

        // -----------------------------------------------------
        // SAVE
        // -----------------------------------------------------

        User savedUser =
                userRepository.save(user);

        // -----------------------------------------------------
        // RETURN SAFE RESPONSE
        // -----------------------------------------------------

        return new AdminUserResponse(
                savedUser
        );
    }

    // =========================================================
    // GET USER BY ID
    // =========================================================

    public AdminUserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " + id
                        )
                );

        return new AdminUserResponse(user);
    }

    // =========================================================
    // ACTIVATE / DEACTIVATE USER
    // =========================================================

    public AdminUserResponse updateUserStatus(
            Long id,
            boolean active) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " + id
                        )
                );

        user.setActive(active);

        User updatedUser =
                userRepository.save(user);

        return new AdminUserResponse(updatedUser);
    }

    public AdminUserResponse updateUser(
            Long id,
            UpdateUserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " + id
                        )
                );

        if (request.getName() != null &&
                !request.getName().trim().isEmpty()) {

            user.setName(request.getName().trim());
        }

        if (request.getEmail() != null &&
                !request.getEmail().trim().isEmpty()) {

            String email = request.getEmail()
                    .trim()
                    .toLowerCase();

            if (!email.equals(user.getEmail()) &&
                    userRepository.existsByEmail(email)) {

                throw new IllegalArgumentException(
                        "Email already exists"
                );
            }

            user.setEmail(email);
        }

        if (request.getMobileNumber() != null &&
                !request.getMobileNumber().trim().isEmpty()) {

            String mobile = request.getMobileNumber().trim();

            if (!mobile.equals(user.getMobileNumber()) &&
                    userRepository.existsByMobileNumber(mobile)) {

                throw new IllegalArgumentException(
                        "Mobile number already exists"
                );
            }

            user.setMobileNumber(mobile);
        }

        // Only change password if admin supplied a new one
        if (request.getPassword() != null &&
                !request.getPassword().trim().isEmpty()) {

            if (request.getPassword().length() < 6) {
                throw new IllegalArgumentException(
                        "Password must contain at least 6 characters"
                );
            }

            user.setPassword(
                    passwordEncoder.encode(
                            request.getPassword()
                    )
            );
        }

        if (request.getRole() != null &&
                !request.getRole().trim().isEmpty()) {

            try {
                user.setRole(
                        Role.valueOf(
                                request.getRole()
                                        .trim()
                                        .toUpperCase()
                        )
                );
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Invalid role"
                );
            }
        }

        User updatedUser = userRepository.save(user);

        return new AdminUserResponse(updatedUser);
    }

    // =========================================================
    // DELETE USER
    // =========================================================

    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " + id
                        )
                );

        userRepository.delete(user);
    }

    // =========================================================
    // CREATE TICKET
    // =========================================================

    public Ticket createTicket(CreateTicketRequest request) {

        if (request.getSubject() == null ||
                request.getSubject().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Subject is required"
            );
        }

        if (request.getCategory() == null ||
                request.getCategory().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Category is required"
            );
        }

        if (request.getPriority() == null ||
                request.getPriority().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Priority is required"
            );
        }

        if (request.getDescription() == null ||
                request.getDescription().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Description is required"
            );
        }

        if (request.getUserId() == null) {

            throw new IllegalArgumentException(
                    "User ID is required"
            );
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " +
                                        request.getUserId()
                        )
                );

        Ticket ticket = new Ticket();

        ticket.setSubject(request.getSubject().trim());
        ticket.setCategory(request.getCategory().trim());
        ticket.setPriority(request.getPriority().trim());
        ticket.setDescription(request.getDescription().trim());

        // Default status
        String status = request.getStatus();

        if (status == null || status.trim().isEmpty()) {
            status = "Open";
        }

        ticket.setStatus(status.trim());

        ticket.setUser(user);

        return ticketRepository.save(ticket);
    }

    // =========================================================
    // UPDATE TICKET
    // =========================================================

    public Ticket updateTicket(Long id, UpdateTicketRequest request) {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        ticket.setSubject(request.getSubject());
        ticket.setCategory(request.getCategory());
        ticket.setPriority(request.getPriority());
        ticket.setDescription(request.getDescription());
        ticket.setStatus(request.getStatus());

        return ticketRepository.save(ticket);
    }

    // =========================================================
    // DELETE TICKET
    // =========================================================

    public void deleteTicket(Long id) {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Ticket not found with id: " + id
                        )
                );

        ticketRepository.delete(ticket);
    }


}