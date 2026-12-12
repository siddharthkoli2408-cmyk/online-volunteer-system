package com.volunteer.volunteer.dto;

public record ApplicationView(Long id, Long eventId, String eventTitle,
                              Long userId, String volunteerName, String volunteerEmail,
                              String status) {
}
