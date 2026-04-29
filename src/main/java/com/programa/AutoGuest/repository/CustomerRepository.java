package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.Customer;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("""
        select distinct c
        from Customer c
        where :term is null
           or :term = ''
           or lower(c.firstName) like lower(concat('%', :term, '%'))
           or lower(c.lastName) like lower(concat('%', :term, '%'))
           or lower(concat(c.firstName, ' ', c.lastName)) like lower(concat('%', :term, '%'))
           or lower(c.phone) like lower(concat('%', :term, '%'))
           or lower(c.email) like lower(concat('%', :term, '%'))
        order by c.lastName, c.firstName
        """)
    List<Customer> search(@Param("term") String term);

    @Query(
        value = """
            select distinct c
            from Customer c
            where :term is null
               or :term = ''
               or lower(c.firstName) like lower(concat('%', :term, '%'))
               or lower(c.lastName) like lower(concat('%', :term, '%'))
               or lower(concat(c.firstName, ' ', c.lastName)) like lower(concat('%', :term, '%'))
               or lower(c.phone) like lower(concat('%', :term, '%'))
               or lower(c.email) like lower(concat('%', :term, '%'))
            """,
        countQuery = """
            select count(distinct c)
            from Customer c
            where :term is null
               or :term = ''
               or lower(c.firstName) like lower(concat('%', :term, '%'))
               or lower(c.lastName) like lower(concat('%', :term, '%'))
               or lower(concat(c.firstName, ' ', c.lastName)) like lower(concat('%', :term, '%'))
               or lower(c.phone) like lower(concat('%', :term, '%'))
               or lower(c.email) like lower(concat('%', :term, '%'))
            """
    )
    Page<Customer> search(@Param("term") String term, Pageable pageable);

    @Query("""
        select count(distinct c)
        from Customer c
        where c.active = true
          and (
              exists (select v.id from Vehicle v where v.customer = c)
              or exists (select w.id from WorkOrder w where w.customer = c)
          )
        """)
    long countActiveWithActivity();
}
