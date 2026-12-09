package com.mentornet.repository;
import com.mentornet.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface UserRepository extends JpaRepository<User,Long> { Optional<User> findByEmailIgnoreCase(String email); List<User> findByRole(Role role); }
