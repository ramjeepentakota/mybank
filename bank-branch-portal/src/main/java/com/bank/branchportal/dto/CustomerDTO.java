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
public class CustomerDTO {

    private Long id;
    private String customerNumber;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String email;
    private String phone;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private String nationality;
    private String occupation;
    private BigDecimal annualIncome;
    private String maritalStatus;
    private String kycStatus;
    private BigDecimal riskScore;
    private Boolean isActive;
    private String createdBy;
    private String approvedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Helper methods
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getFullAddress() {
        StringBuilder address = new StringBuilder(addressLine1);
        if (addressLine2 != null && !addressLine2.trim().isEmpty()) {
            address.append(", ").append(addressLine2);
        }
        address.append(", ").append(city)
               .append(", ").append(state)
               .append(" - ").append(postalCode)
               .append(", ").append(country);
        return address.toString();
    }

    public boolean isKycApproved() {
        return "APPROVED".equals(kycStatus);
    }

    public boolean isHighRisk() {
        return riskScore != null && riskScore.compareTo(BigDecimal.valueOf(70)) > 0;
    }
}