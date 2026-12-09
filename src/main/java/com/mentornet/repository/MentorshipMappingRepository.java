package com.mentornet.repository;
import com.mentornet.model.MentorshipMapping; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface MentorshipMappingRepository extends JpaRepository<MentorshipMapping,Long> { List<MentorshipMapping> findByMentorId(Long id); List<MentorshipMapping> findByStudentId(Long id); boolean existsByMentorIdAndStudentId(Long mentorId,Long studentId); }
