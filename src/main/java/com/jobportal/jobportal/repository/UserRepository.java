package com.jobportal.jobportal.repository;

import com.jobportal.jobportal.model.Role;
import com.jobportal.jobportal.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);
}
