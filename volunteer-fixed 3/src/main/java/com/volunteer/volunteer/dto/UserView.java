package com.volunteer.volunteer.dto;

import com.volunteer.volunteer.entity.User;

/** Safe representation of a user: never exposes the password hash. */
public record UserView(Long id, String name, String email, String phone,
                       String skills, String role, String status) {

    public static UserView of(User u) {
        return new UserView(u.getId(), u.getName(), u.getEmail(), u.getPhone(),
                u.getSkills(), u.getRole(), u.getStatus());
    }
}
