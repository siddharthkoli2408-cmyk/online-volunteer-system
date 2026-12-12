package com.volunteer.volunteer.service;

import com.volunteer.volunteer.entity.User;
import com.volunteer.volunteer.exception.ApiException;
import com.volunteer.volunteer.repository.ApplicationRepository;
import com.volunteer.volunteer.repository.EventRepository;
import com.volunteer.volunteer.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final EventRepository eventRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       ApplicationRepository applicationRepository,
                       EventRepository eventRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.eventRepository = eventRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(String name, String email, String phone,
                         String password, String skills, String role) {

        if (isBlank(name) || isBlank(email) || isBlank(phone) || isBlank(password)) {
            throw ApiException.badRequest("Name, email, phone and password are required");
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (!normalizedEmail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw ApiException.badRequest("Invalid email address");
        }
        if (password.length() < 6) {
            throw ApiException.badRequest("Password must be at least 6 characters");
        }
        // Self-registration is only allowed for these two roles; admins are never self-created.
        if (!User.VOLUNTEER.equals(role) && !User.COORDINATOR.equals(role)) {
            throw ApiException.badRequest("Role must be volunteer or coordinator");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw ApiException.conflict("Email already registered");
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(normalizedEmail);
        user.setPhone(phone.trim());
        user.setSkills(skills == null ? "" : skills.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setStatus(User.COORDINATOR.equals(role) ? User.PENDING : User.APPROVED);
        return userRepository.save(user);
    }

    public User login(String email, String password, String role) {
        if (isBlank(email) || isBlank(password)) {
            throw ApiException.badRequest("Email and password are required");
        }
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .filter(u -> role == null || role.isBlank() || role.equals(u.getRole()))
                .orElseThrow(() -> ApiException.unauthorized("Invalid email, password or role"));

        if (User.PENDING.equals(user.getStatus())) {
            throw ApiException.forbidden("Your account is waiting for administrator approval");
        }
        return user;
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    public List<User> getApprovedCoordinators() {
        return userRepository.findByRoleAndStatus(User.COORDINATOR, User.APPROVED);
    }

    public List<User> getPendingCoordinators() {
        return userRepository.findByRoleAndStatus(User.COORDINATOR, User.PENDING);
    }

    public User approve(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        user.setStatus(User.APPROVED);
        return userRepository.save(user);
    }

    @Transactional
    public void delete(Long id, Long actingUserId) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        if (id.equals(actingUserId)) {
            throw ApiException.badRequest("You cannot delete your own account");
        }
        if (User.ADMIN.equals(user.getRole())) {
            throw ApiException.forbidden("Administrators cannot be deleted");
        }
        // Unassign events that pointed at this coordinator and drop the user's applications
        eventRepository.findByCoordinator(user.getEmail()).forEach(e -> {
            e.setCoordinator(null);
            eventRepository.save(e);
        });
        applicationRepository.deleteByUserId(id);
        userRepository.deleteById(id);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
