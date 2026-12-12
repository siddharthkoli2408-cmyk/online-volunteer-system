package com.volunteer.volunteer.controller;

import com.volunteer.volunteer.dto.ApplicationView;
import com.volunteer.volunteer.entity.User;
import com.volunteer.volunteer.security.CurrentUser;
import com.volunteer.volunteer.service.ApplicationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final CurrentUser currentUser;

    public ApplicationController(ApplicationService applicationService, CurrentUser currentUser) {
        this.applicationService = applicationService;
        this.currentUser = currentUser;
    }

    public record ApplyRequest(Long eventId) { }

    public record StatusRequest(String status) { }

    @PostMapping
    public Map<String, Object> apply(@RequestBody ApplyRequest req, HttpSession session) {
        User volunteer = currentUser.requireRole(session, User.VOLUNTEER);
        var app = applicationService.apply(req.eventId(), volunteer);
        return Map.of("message", "Application submitted", "id", app.getId());
    }

    @GetMapping
    public List<ApplicationView> list(HttpSession session) {
        return applicationService.listFor(currentUser.require(session));
    }

    @PutMapping("/{id}/status")
    public ApplicationView updateStatus(@PathVariable Long id, @RequestBody StatusRequest req,
                                        HttpSession session) {
        User actor = currentUser.requireRole(session, User.ADMIN, User.COORDINATOR);
        return applicationService.updateStatus(id, req.status(), actor);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> withdraw(@PathVariable Long id, HttpSession session) {
        User volunteer = currentUser.requireRole(session, User.VOLUNTEER);
        applicationService.withdraw(id, volunteer);
        return Map.of("message", "Application withdrawn");
    }
}
