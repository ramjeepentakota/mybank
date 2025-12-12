package com.bank.branchportal.service;

import com.bank.branchportal.dto.AccountDTO;
import com.bank.branchportal.entity.*;
import com.bank.branchportal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AccountTypeRepository accountTypeRepository;
    private final UserRepository userRepository;

    public List<AccountDTO> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<AccountDTO> getAccountById(Long id) {
        return accountRepository.findById(id)
                .map(this::toDTO);
    }

    public Optional<AccountDTO> getAccountByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .map(this::toDTO);
    }

    public List<AccountDTO> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public AccountDTO createAccount(AccountDTO accountDTO, Long createdByUserId) {
        if (accountRepository.existsByAccountNumber(accountDTO.getAccountNumber())) {
            throw new IllegalArgumentException("Account number already exists");
        }

        Customer customer = customerRepository.findById(accountDTO.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        AccountType accountType = accountTypeRepository.findByCode(accountDTO.getAccountType())
                .orElseThrow(() -> new IllegalArgumentException("Account type not found"));

        User createdBy = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new IllegalArgumentException("Created by user not found"));

        Account account = new Account();
        account.setAccountNumber(accountDTO.getAccountNumber());
        account.setCustomer(customer);
        account.setAccountType(accountType);
        account.setBranchCode(accountDTO.getBranchCode());
        account.setCurrency(accountDTO.getCurrency() != null ? accountDTO.getCurrency() : "INR");
        account.setBalance(BigDecimal.ZERO);
        account.setAvailableBalance(BigDecimal.ZERO);
        account.setStatus("PENDING");
        account.setFrozen(false);
        account.setCreatedBy(createdBy);

        Account savedAccount = accountRepository.save(account);
        return toDTO(savedAccount);
    }

    public AccountDTO updateAccount(Long id, AccountDTO accountDTO) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        // Check for unique constraints
        if (!account.getAccountNumber().equals(accountDTO.getAccountNumber()) &&
            accountRepository.existsByAccountNumber(accountDTO.getAccountNumber())) {
            throw new IllegalArgumentException("Account number already exists");
        }

        account.setBranchCode(accountDTO.getBranchCode());
        account.setCurrency(accountDTO.getCurrency());
        account.setFrozen(accountDTO.getFrozen());

        Account savedAccount = accountRepository.save(account);
        return toDTO(savedAccount);
    }

    public void approveAccount(Long accountId, Long approvedByUserId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        User approvedBy = userRepository.findById(approvedByUserId)
                .orElseThrow(() -> new IllegalArgumentException("Approved by user not found"));

        account.setStatus("ACTIVE");
        account.setOpenedDate(LocalDate.now());
        account.setApprovedBy(approvedBy);
        accountRepository.save(account);
    }

    public void freezeAccount(Long accountId, String reason, Long frozenByUserId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        User frozenBy = userRepository.findById(frozenByUserId)
                .orElseThrow(() -> new IllegalArgumentException("Frozen by user not found"));

        account.freeze(reason, frozenBy);
        accountRepository.save(account);
    }

    public void unfreezeAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        account.unfreeze();
        accountRepository.save(account);
    }

    public void closeAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        account.setStatus("CLOSED");
        account.setClosedDate(LocalDate.now());
        accountRepository.save(account);
    }

    public void creditAccount(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        account.credit(amount);
        accountRepository.save(account);
    }

    public void debitAccount(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        account.debit(amount);
        accountRepository.save(account);
    }

    public List<AccountDTO> getAccountsByStatus(String status) {
        return accountRepository.findByStatus(status).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<AccountDTO> getAccountsByBranch(String branchCode) {
        return accountRepository.findByBranchCode(branchCode).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public long getActiveAccountCount() {
        return accountRepository.countActiveAccounts();
    }

    public BigDecimal getTotalBalance() {
        BigDecimal total = accountRepository.getTotalBalance();
        return total != null ? total : BigDecimal.ZERO;
    }

    public void transferFunds(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        Account fromAccount = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));
        Account toAccount = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Destination account not found"));

        if (!"ACTIVE".equals(fromAccount.getStatus())) {
            throw new IllegalArgumentException("Source account is not active");
        }
        if (!"ACTIVE".equals(toAccount.getStatus())) {
            throw new IllegalArgumentException("Destination account is not active");
        }
        if (fromAccount.getFrozen()) {
            throw new IllegalArgumentException("Source account is frozen");
        }
        if (toAccount.getFrozen()) {
            throw new IllegalArgumentException("Destination account is frozen");
        }
        if (fromAccount.getAvailableBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds in source account");
        }

        fromAccount.debit(amount);
        toAccount.credit(amount);

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
    }

    private AccountDTO toDTO(Account account) {
        return AccountDTO.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .customerId(account.getCustomer().getId())
                .customerName(account.getCustomer().getFullName())
                .customerNumber(account.getCustomer().getCustomerNumber())
                .accountType(account.getAccountType().getName())
                .branchCode(account.getBranchCode())
                .currency(account.getCurrency())
                .balance(account.getBalance())
                .availableBalance(account.getAvailableBalance())
                .status(account.getStatus())
                .openedDate(account.getOpenedDate())
                .closedDate(account.getClosedDate())
                .frozen(account.getFrozen())
                .frozenReason(account.getFrozenReason())
                .frozenBy(account.getFrozenBy() != null ? account.getFrozenBy().getFullName() : null)
                .frozenAt(account.getFrozenAt())
                .createdBy(account.getCreatedBy() != null ? account.getCreatedBy().getFullName() : null)
                .approvedBy(account.getApprovedBy() != null ? account.getApprovedBy().getFullName() : null)
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}