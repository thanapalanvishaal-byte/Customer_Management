package com.cms.repository;

import com.cms.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByNicNumber(String nicNumber);

    boolean existsByNicNumberAndIdNot(String nicNumber, Long id);

    Optional<Customer> findByNicNumber(String nicNumber);

    @Query("SELECT c FROM Customer c WHERE " +
           "(:search IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           " OR c.nicNumber LIKE CONCAT('%', :search, '%'))")
    Page<Customer> findAllWithSearch(@Param("search") String search, Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.id IN :ids")
    List<Customer> findAllByIdIn(@Param("ids") List<Long> ids);
}
