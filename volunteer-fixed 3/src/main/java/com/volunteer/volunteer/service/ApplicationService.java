package com.volunteer.volunteer.service;

import com.volunteer.volunteer.dto.ApplicationView;
import com.volunteer.volunteer.entity.Application;
import com.volunteer.volunteer.entity.Event;
import com.volunteer.volunteer.entity.User;
import com.volunteer.volunteer.exception.ApiException;
import com.volunteer.volunteer.repository.ApplicationRepository;
import com.volunteer.volunteer.repository.EventRepository;
import com.volunteer.volunteer.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private static final Set<String> STATUSES =
            Set.of(Application.PENDING, Application.APPROVED, Application.REJECTED);

    private final ApplicationRepository applicationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public ApplicationService(ApplicationRepository applicationRepository,
                              EventRepository eventRepository,
                              UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    public Application apply(Long eventId, User volunteer) {
        if (eventId == null || !eventRepository.existsById(eventId)) {
            throw ApiException.notFound("Event not found");
        }
        if (applicationRepository.existsByEventIdAndUserId(eventId, volunteer.getId())) {
            throw ApiException.conflict("You have already applied for this event");
        }
        return applicationRepository.save(new Application(eventId, volunteer.getId()));
    }

    /** Applications visible to the given user, depending on role. */
    public List<ApplicationView> listFor(User user) {
        List<Application> apps;
        if (User.ADMIN.equals(user.getRole())) {
            apps = applicationRepository.findAll();
        } else if (User.COORDINATOR.equals(user.getRole())) {
            List<Long> ids = eventRepository.findByCoordinator(user.getEmail())
                    .stream().map(Event::getId).toList();
            apps = ids.isEmpty() ? List.of() : applicationRepository.findByEventIdIn(ids);
        } else {
            apps = applicationRepository.findByUserId(user.getId());
        }
        return toViews(apps);
    }

    public ApplicationView updateStatus(Long id, String status, User actor) {
        if (status == null || !STATUSES.contains(status)) {
            throw ApiException.badRequest("Status must be pending, approved or rejected");
        }
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Application not found"));

        if (User.COORDINATOR.equals(actor.getRole())) {
            Event event = eventRepository.findById(app.getEventId())
                    .orElseThrow(() -> ApiException.notFound("Event not found"));
            if (!actor.getEmail().equals(event.getCoordinator())) {
                throw ApiException.forbidden("This event is not assigned to you");
            }
        }
        app.setStatus(status);
        return toViews(List.of(applicationRepository.save(app))).get(0);
    }

    public void withdraw(Long id, User volunteer) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Application not found"));
        if (!app.getUserId().equals(volunteer.getId())) {
            throw ApiException.forbidden("Not your application");
        }
        applicationRepository.deleteById(id);
    }

    private List<ApplicationView> toViews(List<Application> apps) {
        Map<Long, Event> events = eventRepository.findAllById(
                apps.stream().map(Application::getEventId).distinct().toList())
                .stream().collect(Collectors.toMap(Event::getId, Function.identity()));
        Map<Long, User> users = userRepository.findAllById(
                apps.stream().map(Application::getUserId).distinct().toList())
                .stream().collect(Collectors.toMap(User::getId, Function.identity()));

        return apps.stream().map(a -> {
            Event e = events.get(a.getEventId());
            User u = users.get(a.getUserId());
            return new ApplicationView(a.getId(), a.getEventId(),
                    e == null ? "Deleted event" : e.getTitle(),
                    a.getUserId(),
                    u == null ? "Unknown" : u.getName(),
                    u == null ? "" : u.getEmail(),
                    a.getStatus());
        }).toList();
    }
}
