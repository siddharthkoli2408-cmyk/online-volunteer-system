package com.volunteer.volunteer.service;

import com.volunteer.volunteer.entity.Event;
import com.volunteer.volunteer.entity.User;
import com.volunteer.volunteer.exception.ApiException;
import com.volunteer.volunteer.repository.ApplicationRepository;
import com.volunteer.volunteer.repository.EventRepository;
import com.volunteer.volunteer.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public EventService(EventRepository eventRepository,
                        ApplicationRepository applicationRepository,
                        UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    public Event createEvent(Event event) {
        validate(event);
        event.setStatus(blank(event.getStatus()) ? "Open" : event.getStatus());
        return eventRepository.save(event);
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public List<Event> getEventsForCoordinator(String email) {
        return eventRepository.findByCoordinator(email);
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Event not found"));
    }

    public Event updateEvent(Long id, Event updated) {
        validate(updated);
        Event event = getEventById(id);
        event.setTitle(updated.getTitle().trim());
        event.setDescription(updated.getDescription());
        event.setLocation(updated.getLocation());
        event.setDate(updated.getDate());
        event.setTasks(updated.getTasks());
        event.setCoordinator(updated.getCoordinator());
        if (!blank(updated.getStatus())) {
            event.setStatus(updated.getStatus());
        }
        return eventRepository.save(event);
    }

    @Transactional
    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw ApiException.notFound("Event not found");
        }
        applicationRepository.deleteByEventId(id);
        eventRepository.deleteById(id);
    }

    private void validate(Event e) {
        if (blank(e.getTitle()) || blank(e.getDescription()) || blank(e.getDate())
                || blank(e.getLocation()) || blank(e.getTasks())) {
            throw ApiException.badRequest("Title, description, date, location and tasks are required");
        }
        if (blank(e.getCoordinator())) {
            throw ApiException.badRequest("A coordinator must be assigned");
        }
        boolean validCoordinator = userRepository.findByEmail(e.getCoordinator())
                .filter(u -> User.COORDINATOR.equals(u.getRole()) && User.APPROVED.equals(u.getStatus()))
                .isPresent();
        if (!validCoordinator) {
            throw ApiException.badRequest("Coordinator must be an approved coordinator account");
        }
    }

    private static boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
