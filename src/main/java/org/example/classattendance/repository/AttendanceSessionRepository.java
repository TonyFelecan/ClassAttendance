package org.example.classattendance.repository;

import org.example.classattendance.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    Optional<AttendanceSession> findBySessionCode(String sessionCode);
    List<AttendanceSession> findByCourseIdOrderByCreatedAtDesc(Long courseId);
    List<AttendanceSession> findByActiveTrue();
}

