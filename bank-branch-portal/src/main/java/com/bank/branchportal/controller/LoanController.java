package com.bank.branchportal.controller;

import com.bank.branchportal.dto.LoanDTO;
import com.bank.branchportal.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
@Tag(name = "Loan Management", description = "APIs for managing loans")
public class LoanController {

    private final LoanService loanService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Get all loans", description = "Retrieve a list of all loans")
    public ResponseEntity<List<LoanDTO>> getAllLoans() {
        List<LoanDTO> loans = loanService.getAllLoans();
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Get loan by ID", description = "Retrieve a specific loan by its ID")
    public ResponseEntity<LoanDTO> getLoanById(@PathVariable Long id) {
        return loanService.getLoanById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Get loan by number", description = "Retrieve a loan by its loan number")
    public ResponseEntity<LoanDTO> getLoanByNumber(@RequestParam String loanNumber) {
        return loanService.getLoanByLoanNumber(loanNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Get loans by customer", description = "Retrieve all loans for a specific customer")
    public ResponseEntity<List<LoanDTO>> getLoansByCustomer(@PathVariable Long customerId) {
        List<LoanDTO> loans = loanService.getLoansByCustomer(customerId);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Get loans by status", description = "Retrieve loans filtered by status")
    public ResponseEntity<List<LoanDTO>> getLoansByStatus(@PathVariable String status) {
        List<LoanDTO> loans = loanService.getLoansByStatus(status);
        return ResponseEntity.ok(loans);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Create new loan", description = "Create a new loan application")
    public ResponseEntity<LoanDTO> createLoan(@RequestBody LoanDTO loanDTO, Authentication authentication) {
        // Extract user ID from authentication
        Long createdByUserId = 1L; // Placeholder
        LoanDTO createdLoan = loanService.createLoan(loanDTO, createdByUserId);
        return ResponseEntity.ok(createdLoan);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Update loan", description = "Update an existing loan's information")
    public ResponseEntity<LoanDTO> updateLoan(@PathVariable Long id, @RequestBody LoanDTO loanDTO) {
        LoanDTO updatedLoan = loanService.updateLoan(id, loanDTO);
        return ResponseEntity.ok(updatedLoan);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "Approve loan", description = "Approve a pending loan application")
    public ResponseEntity<Void> approveLoan(@PathVariable Long id, Authentication authentication) {
        // Extract user ID from authentication
        Long approvedByUserId = 1L; // Placeholder
        loanService.approveLoan(id, approvedByUserId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/disburse")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "Disburse loan", description = "Disburse funds for an approved loan")
    public ResponseEntity<Void> disburseLoan(@PathVariable Long id) {
        loanService.disburseLoan(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "Reject loan", description = "Reject a pending loan application")
    public ResponseEntity<Void> rejectLoan(@PathVariable Long id) {
        loanService.rejectLoan(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/repay")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Mark loan as repaid", description = "Mark a loan as fully repaid")
    public ResponseEntity<Void> markAsRepaid(@PathVariable Long id) {
        loanService.markAsRepaid(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/stats/active-count")
    @Operation(summary = "Get active loan count", description = "Get the count of active loans")
    public ResponseEntity<Long> getActiveLoanCount() {
        long count = loanService.getActiveLoanCount();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/stats/total-amount")
    @Operation(summary = "Get total active loan amount", description = "Get the total amount of active loans")
    public ResponseEntity<BigDecimal> getTotalActiveLoanAmount() {
        BigDecimal total = loanService.getTotalActiveLoanAmount();
        return ResponseEntity.ok(total);
    }
}