package com.bank.branchportal.repository;

import com.bank.branchportal.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCustomerNumber(String customerNumber);

    Optional<Customer> findByEmail(String email);

    boolean existsByCustomerNumber(String customerNumber);

    boolean existsByEmail(String email);

    List<Customer> findByKycStatus(String kycStatus);

    List<Customer> findByIsActiveTrue();

    @Query("SELECT c FROM Customer c WHERE c.riskScore >= :minScore")
    List<Customer> findHighRiskCustomers(@Param("minScore") double minScore);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.kycStatus = 'APPROVED'")
    long countApprovedCustomers();

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.isActive = true")
    long countActiveCustomers();
}