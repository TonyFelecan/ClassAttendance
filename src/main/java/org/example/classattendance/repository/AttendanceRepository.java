package org.example.classattendance.repository;

import org.example.classattendance.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findBySessionIdAndStudentId(Long sessionId, Long studentId);
    List<Attendance> findBySessionId(Long sessionId);
    List<Attendance> findByStudentIdOrderByCheckInTimeDesc(Long studentId);
    boolean existsBySessionIdAndStudentId(Long sessionId, Long studentId);
}

