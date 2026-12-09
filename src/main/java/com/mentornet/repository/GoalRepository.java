package com.mentornet.repository;
import com.mentornet.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface GoalRepository extends JpaRepository<Goal,Long> { List<Goal> findByStudentIdOrderByTargetDateAsc(Long id); long countByStudentIdAndStatus(Long id,GoalStatus status); }
