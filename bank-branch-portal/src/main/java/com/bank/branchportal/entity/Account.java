package com.bank.branchportal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String accountNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_type_id", nullable = false)
    private AccountType accountType;

    @Column(nullable = false)
    private String branchCode;

    @Builder.Default
    @Column(nullable = false)
    private String currency = "INR";

    @Builder.Default
    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @Builder.Default
    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false)
    private String status = "PENDING";

    private LocalDate openedDate;

    private LocalDate closedDate;

    @Builder.Default
    @Column(nullable = false)
    private Boolean frozen = false;

    private String frozenReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "frozen_by")
    private User frozenBy;

    private LocalDateTime frozenAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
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

    public void debit(BigDecimal amount) {
        if (!canDebit(amount)) {
            throw new IllegalStateException("Cannot debit from account");
        }
        this.balance = this.balance.subtract(amount);
        this.availableBalance = this.availableBalance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        if (!canCredit(amount)) {
            throw new IllegalStateException("Cannot credit to account");
        }
        this.balance = this.balance.add(amount);
        this.availableBalance = this.availableBalance.add(amount);
    }

    public void freeze(String reason, User frozenBy) {
        this.frozen = true;
        this.frozenReason = reason;
        this.frozenBy = frozenBy;
        this.frozenAt = LocalDateTime.now();
    }

    public void unfreeze() {
        this.frozen = false;
        this.frozenReason = null;
        this.frozenBy = null;
        this.frozenAt = null;
    }
}