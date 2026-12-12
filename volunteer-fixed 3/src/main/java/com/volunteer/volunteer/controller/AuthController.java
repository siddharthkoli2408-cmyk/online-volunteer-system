package com.volunteer.volunteer.controller;

import com.volunteer.volunteer.dto.UserView;
import com.volunteer.volunteer.entity.User;
import com.volunteer.volunteer.security.CurrentUser;
import com.volunteer.volunteer.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final CurrentUser currentUser;

    public AuthController(UserService userService, CurrentUser currentUser) {
        this.userService = userService;
        this.currentUser = currentUser;
    }

    public record RegisterRequest(String name, String email, String phone,
                                  String password, String skills, String role) { }

    public record LoginRequest(String email, String password, String role) { }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterRequest req) {
        User user = userService.register(req.name(), req.email(), req.phone(),
                req.password(), req.skills(), req.role());
        String message = User.PENDING.equals(user.getStatus())
                ? "Registration successful. Waiting for administrator approval."
                : "Registration successful. You can log in now.";
        return Map.of("message", message, "user", UserView.of(user));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest req, HttpServletRequest request) {
        User user = userService.login(req.email(), req.password(), req.role());

        // Start a fresh session on login (prevents session fixation)
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        request.getSession(true).setAttribute(CurrentUser.SESSION_KEY, user.getId());

        return Map.of("message", "Login successful", "user", UserView.of(user));
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpSession session) {
        session.invalidate();
        return Map.of("message", "Logged out");
    }

    /** Returns the logged-in user (used by the frontend to restore a session after page reload). */
    @GetMapping("/me")
    public UserView me(HttpSession session) {
        return UserView.of(currentUser.require(session));
    }
}
