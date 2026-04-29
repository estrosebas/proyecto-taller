package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = {"role", "branch"})
    Page<User> findAllByOrderByLastNameAscFirstNameAsc(Pageable pageable);

    @EntityGraph(attributePaths = {"role", "branch"})
    Optional<User> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"role", "branch"})
    Optional<User> findByEmail(String email);

    @EntityGraph(attributePaths = {"role", "branch"})
    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
