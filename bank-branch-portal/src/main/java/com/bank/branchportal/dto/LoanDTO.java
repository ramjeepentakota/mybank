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
public class LoanDTO {

    private Long id;
    private String loanNumber;
    private Long customerId;
    private String customerName;
    private String loanType;
    private BigDecimal principalAmount;
    private BigDecimal interestRate;
    private Integer termMonths;
    private BigDecimal monthlyPayment;
    private BigDecimal totalAmount;
    private String status;
    private LocalDate applicationDate;
    private LocalDate approvalDate;
    private LocalDate disbursementDate;
    private String purpose;
    private String collateralDetails;
    private String createdBy;
    private String approvedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Helper methods
    public boolean isApproved() {
        return "APPROVED".equals(status) || "ACTIVE".equals(status);
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    public boolean isRepaid() {
        return "REPAID".equals(status);
    }
}