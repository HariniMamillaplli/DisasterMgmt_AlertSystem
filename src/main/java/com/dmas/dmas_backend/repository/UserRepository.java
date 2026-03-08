package com.dmas.dmas_backend.repository;

import com.dmas.dmas_backend.model.User;
import com.dmas.dmas_backend.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRole(Role role);
}
