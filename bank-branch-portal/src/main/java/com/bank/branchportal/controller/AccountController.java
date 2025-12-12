package com.bank.branchportal.controller;

import com.bank.branchportal.dto.AccountDTO;
import com.bank.branchportal.service.AccountService;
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
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Management", description = "APIs for managing bank accounts")
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER') or hasRole('TELLER')")
    @Operation(summary = "Get all accounts", description = "Retrieve a list of all accounts")
    public ResponseEntity<List<AccountDTO>> getAllAccounts() {
        List<AccountDTO> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER') or hasRole('TELLER')")
    @Operation(summary = "Get account by ID", description = "Retrieve a specific account by its ID")
    public ResponseEntity<AccountDTO> getAccountById(@PathVariable Long id) {
        return accountService.getAccountById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER') or hasRole('TELLER')")
    @Operation(summary = "Get account by number", description = "Retrieve an account by its account number")
    public ResponseEntity<AccountDTO> getAccountByNumber(@RequestParam String accountNumber) {
        return accountService.getAccountByAccountNumber(accountNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER') or hasRole('TELLER')")
    @Operation(summary = "Get accounts by customer", description = "Retrieve all accounts for a specific customer")
    public ResponseEntity<List<AccountDTO>> getAccountsByCustomer(@PathVariable Long customerId) {
        List<AccountDTO> accounts = accountService.getAccountsByCustomerId(customerId);
        return ResponseEntity.ok(accounts);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Create new account", description = "Create a new bank account")
    public ResponseEntity<AccountDTO> createAccount(@RequestBody AccountDTO accountDTO, Authentication authentication) {
        // Extract user ID from authentication
        Long createdByUserId = 1L; // Placeholder
        AccountDTO createdAccount = accountService.createAccount(accountDTO, createdByUserId);
        return ResponseEntity.ok(createdAccount);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Update account", description = "Update an existing account's information")
    public ResponseEntity<AccountDTO> updateAccount(@PathVariable Long id, @RequestBody AccountDTO accountDTO) {
        AccountDTO updatedAccount = accountService.updateAccount(id, accountDTO);
        return ResponseEntity.ok(updatedAccount);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "Approve account", description = "Approve a pending account opening")
    public ResponseEntity<Void> approveAccount(@PathVariable Long id, Authentication authentication) {
        // Extract user ID from authentication
        Long approvedByUserId = 1L; // Placeholder
        accountService.approveAccount(id, approvedByUserId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/freeze")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "Freeze account", description = "Freeze an account")
    public ResponseEntity<Void> freezeAccount(
            @PathVariable Long id,
            @RequestParam String reason,
            Authentication authentication) {
        // Extract user ID from authentication
        Long frozenByUserId = 1L; // Placeholder
        accountService.freezeAccount(id, reason, frozenByUserId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/unfreeze")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "Unfreeze account", description = "Unfreeze a frozen account")
    public ResponseEntity<Void> unfreezeAccount(@PathVariable Long id) {
        accountService.unfreezeAccount(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "Close account", description = "Close an account")
    public ResponseEntity<Void> closeAccount(@PathVariable Long id) {
        accountService.closeAccount(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/credit")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER') or hasRole('TELLER')")
    @Operation(summary = "Credit account", description = "Credit money to an account")
    public ResponseEntity<Void> creditAccount(@PathVariable Long id, @RequestParam BigDecimal amount) {
        accountService.creditAccount(id, amount);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/debit")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER') or hasRole('TELLER')")
    @Operation(summary = "Debit account", description = "Debit money from an account")
    public ResponseEntity<Void> debitAccount(@PathVariable Long id, @RequestParam BigDecimal amount) {
        accountService.debitAccount(id, amount);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER') or hasRole('TELLER')")
    @Operation(summary = "Transfer funds between accounts", description = "Transfer money from one account to another")
    public ResponseEntity<Void> transferFunds(
            @RequestParam Long fromAccountId,
            @RequestParam Long toAccountId,
            @RequestParam BigDecimal amount) {
        accountService.transferFunds(fromAccountId, toAccountId, amount);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Get accounts by status", description = "Retrieve accounts filtered by status")
    public ResponseEntity<List<AccountDTO>> getAccountsByStatus(@PathVariable String status) {
        List<AccountDTO> accounts = accountService.getAccountsByStatus(status);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/branch/{branchCode}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Get accounts by branch", description = "Retrieve accounts for a specific branch")
    public ResponseEntity<List<AccountDTO>> getAccountsByBranch(@PathVariable String branchCode) {
        List<AccountDTO> accounts = accountService.getAccountsByBranch(branchCode);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/stats/active-count")
    @Operation(summary = "Get active account count", description = "Get the count of active accounts")
    public ResponseEntity<Long> getActiveAccountCount() {
        long count = accountService.getActiveAccountCount();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/stats/total-balance")
    @Operation(summary = "Get total balance", description = "Get the total balance across all active accounts")
    public ResponseEntity<BigDecimal> getTotalBalance() {
        BigDecimal total = accountService.getTotalBalance();
        return ResponseEntity.ok(total);
    }
}