package com.volunteer.volunteer.controller;

import com.volunteer.volunteer.dto.UserView;
import com.volunteer.volunteer.entity.User;
import com.volunteer.volunteer.security.CurrentUser;
import com.volunteer.volunteer.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Administrator-only user management. */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final CurrentUser currentUser;

    public UserController(UserService userService, CurrentUser currentUser) {
        this.userService = userService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<UserView> all(HttpSession session) {
        currentUser.requireRole(session, User.ADMIN);
        return userService.getAll().stream().map(UserView::of).toList();
    }

    @GetMapping("/coordinators")
    public List<UserView> coordinators(HttpSession session) {
        currentUser.requireRole(session, User.ADMIN);
        return userService.getApprovedCoordinators().stream().map(UserView::of).toList();
    }

    @GetMapping("/coordinators/pending")
    public List<UserView> pendingCoordinators(HttpSession session) {
        currentUser.requireRole(session, User.ADMIN);
        return userService.getPendingCoordinators().stream().map(UserView::of).toList();
    }

    @PutMapping("/{id}/approve")
    public UserView approve(@PathVariable Long id, HttpSession session) {
        currentUser.requireRole(session, User.ADMIN);
        return UserView.of(userService.approve(id));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id, HttpSession session) {
        User admin = currentUser.requireRole(session, User.ADMIN);
        userService.delete(id, admin.getId());
        return Map.of("message", "User deleted");
    }
}
