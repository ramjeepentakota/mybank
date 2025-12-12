package com.bank.branchportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountDTO {

    private Long id;
    private String accountNumber;
    private Long customerId;
    private String customerName;
    private String customerNumber;
    private String accountType;
    private String branchCode;
    private String currency;
    private BigDecimal balance;
    private BigDecimal availableBalance;
    private String status;
    private LocalDate openedDate;
    private LocalDate closedDate;
    private Boolean frozen;
    private String frozenReason;
    private String frozenBy;
    private LocalDateTime frozenAt;
    private String createdBy;
    private String approvedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Helper methods
    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    public boolean isFrozen() {
        return frozen;
    }

    public boolean canDebit(BigDecimal amount) {
        return !frozen && isActive() && availableBalance.compareTo(amount) >= 0;
    }

    public boolean canCredit(BigDecimal amount) {
        return !frozen && isActive();
    }
}