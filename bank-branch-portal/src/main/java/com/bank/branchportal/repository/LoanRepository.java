package com.bank.branchportal.repository;

import com.bank.branchportal.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    Optional<Loan> findByLoanNumber(String loanNumber);

    boolean existsByLoanNumber(String loanNumber);

    List<Loan> findByCustomerId(Long customerId);

    List<Loan> findByStatus(String status);

    List<Loan> findByLoanType(String loanType);

    @Query("SELECT l FROM Loan l WHERE l.status IN ('ACTIVE', 'APPROVED')")
    List<Loan> findActiveLoans();

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.status = 'ACTIVE'")
    long countActiveLoans();

    @Query("SELECT SUM(l.principalAmount) FROM Loan l WHERE l.status = 'ACTIVE'")
    java.math.BigDecimal sumActiveLoanAmounts();

    @Query("SELECT l FROM Loan l WHERE l.customer.id = :customerId AND l.status = 'ACTIVE'")
    List<Loan> findActiveLoansByCustomer(@Param("customerId") Long customerId);
}