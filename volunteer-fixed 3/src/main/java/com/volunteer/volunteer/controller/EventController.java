package com.volunteer.volunteer.controller;

import com.volunteer.volunteer.entity.Event;
import com.volunteer.volunteer.entity.User;
import com.volunteer.volunteer.security.CurrentUser;
import com.volunteer.volunteer.service.EventService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final CurrentUser currentUser;

    public EventController(EventService eventService, CurrentUser currentUser) {
        this.eventService = eventService;
        this.currentUser = currentUser;
    }

    @PostMapping
    public Event create(@RequestBody Event event, HttpSession session) {
        currentUser.requireRole(session, User.ADMIN);
        return eventService.createEvent(event);
    }

    /** Admins and volunteers see all events; coordinators see only the events assigned to them. */
    @GetMapping
    public List<Event> list(HttpSession session) {
        User user = currentUser.require(session);
        if (User.COORDINATOR.equals(user.getRole())) {
            return eventService.getEventsForCoordinator(user.getEmail());
        }
        return eventService.getAllEvents();
    }

    @GetMapping("/{id}")
    public Event get(@PathVariable Long id, HttpSession session) {
        currentUser.require(session);
        return eventService.getEventById(id);
    }

    @PutMapping("/{id}")
    public Event update(@PathVariable Long id, @RequestBody Event event, HttpSession session) {
        currentUser.requireRole(session, User.ADMIN);
        return eventService.updateEvent(id, event);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id, HttpSession session) {
        currentUser.requireRole(session, User.ADMIN);
        eventService.deleteEvent(id);
        return Map.of("message", "Event deleted successfully");
    }
}
