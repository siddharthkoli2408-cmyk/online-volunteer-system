package com.volunteer.volunteer.repository;

import com.volunteer.volunteer.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByUserId(Long userId);

    List<Application> findByEventId(Long eventId);

    List<Application> findByEventIdIn(List<Long> eventIds);

    boolean existsByEventIdAndUserId(Long eventId, Long userId);

    void deleteByEventId(Long eventId);

    void deleteByUserId(Long userId);
}
