package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.Vehicle;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    boolean existsByPlateIgnoreCase(String plate);

    boolean existsByPlateIgnoreCaseAndIdNot(String plate, Long id);

    boolean existsByCustomerId(Long customerId);

    @EntityGraph(attributePaths = {"customer", "model", "model.brand"})
    List<Vehicle> findAllByOrderByPlate();

    @EntityGraph(attributePaths = {"customer", "model", "model.brand"})
    Page<Vehicle> findAllByOrderByPlate(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "model", "model.brand"})
    @Query("select v from Vehicle v where v.id = :id")
    Optional<Vehicle> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"customer", "model", "model.brand"})
    @Query("""
        select distinct v
        from Vehicle v
        join v.customer c
        join v.model m
        join m.brand b
        where :term is null
           or :term = ''
           or lower(v.plate) like lower(concat('%', :term, '%'))
           or lower(b.name) like lower(concat('%', :term, '%'))
           or lower(m.name) like lower(concat('%', :term, '%'))
           or lower(c.firstName) like lower(concat('%', :term, '%'))
           or lower(c.lastName) like lower(concat('%', :term, '%'))
           or lower(concat(c.firstName, ' ', c.lastName)) like lower(concat('%', :term, '%'))
        order by v.plate
        """)
    List<Vehicle> search(@Param("term") String term);

    @EntityGraph(attributePaths = {"customer", "model", "model.brand"})
    @Query(
        value = """
            select distinct v
            from Vehicle v
            join v.customer c
            join v.model m
            join m.brand b
            where :term is null
               or :term = ''
               or lower(v.plate) like lower(concat('%', :term, '%'))
               or lower(b.name) like lower(concat('%', :term, '%'))
               or lower(m.name) like lower(concat('%', :term, '%'))
               or lower(c.firstName) like lower(concat('%', :term, '%'))
               or lower(c.lastName) like lower(concat('%', :term, '%'))
               or lower(concat(c.firstName, ' ', c.lastName)) like lower(concat('%', :term, '%'))
            """,
        countQuery = """
            select count(distinct v)
            from Vehicle v
            join v.customer c
            join v.model m
            join m.brand b
            where :term is null
               or :term = ''
               or lower(v.plate) like lower(concat('%', :term, '%'))
               or lower(b.name) like lower(concat('%', :term, '%'))
               or lower(m.name) like lower(concat('%', :term, '%'))
               or lower(c.firstName) like lower(concat('%', :term, '%'))
               or lower(c.lastName) like lower(concat('%', :term, '%'))
               or lower(concat(c.firstName, ' ', c.lastName)) like lower(concat('%', :term, '%'))
            """
    )
    Page<Vehicle> search(@Param("term") String term, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "model", "model.brand"})
    List<Vehicle> findByCustomerIdOrderByPlate(Long customerId);

    @EntityGraph(attributePaths = {"customer", "model", "model.brand"})
    Page<Vehicle> findByCustomerIdOrderByPlate(Long customerId, Pageable pageable);
}
