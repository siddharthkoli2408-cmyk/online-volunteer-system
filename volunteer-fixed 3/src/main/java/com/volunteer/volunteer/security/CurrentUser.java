package com.volunteer.volunteer.security;

import com.volunteer.volunteer.entity.User;
import com.volunteer.volunteer.exception.ApiException;
import com.volunteer.volunteer.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/** Resolves the logged-in user from the HTTP session and enforces roles. */
@Component
public class CurrentUser {

    public static final String SESSION_KEY = "userId";

    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User require(HttpSession session) {
        Object id = session.getAttribute(SESSION_KEY);
        if (!(id instanceof Long userId)) {
            throw ApiException.unauthorized("Please log in");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.unauthorized("Please log in"));
        if (!User.APPROVED.equals(user.getStatus())) {
            throw ApiException.forbidden("Account not approved");
        }
        return user;
    }

    public User requireRole(HttpSession session, String... roles) {
        User user = require(session);
        if (!Arrays.asList(roles).contains(user.getRole())) {
            throw ApiException.forbidden("You are not allowed to do this");
        }
        return user;
    }
}
