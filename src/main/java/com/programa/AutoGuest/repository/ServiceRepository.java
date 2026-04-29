package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.Service;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRepository extends JpaRepository<Service, Long> {

    @EntityGraph(attributePaths = "category")
    Page<Service> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Optional<Service> findById(Long id);
}
