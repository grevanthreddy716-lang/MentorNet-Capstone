package com.mentornet.repository;
import com.mentornet.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface MentoringSessionRepository extends JpaRepository<MentoringSession,Long> { List<MentoringSession> findByStudentIdOrderBySessionDateDesc(Long id); List<MentoringSession> findByMentorIdOrderBySessionDateDesc(Long id); long countByMentorIdAndStatus(Long id,SessionStatus status); long countByStudentIdAndStatus(Long id,SessionStatus status); long countByStatus(SessionStatus status); }
