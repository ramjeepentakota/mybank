package com.bank.branchportal.service;

import com.bank.branchportal.dto.LoanDTO;
import com.bank.branchportal.entity.Customer;
import com.bank.branchportal.entity.Loan;
import com.bank.branchportal.entity.User;
import com.bank.branchportal.repository.CustomerRepository;
import com.bank.branchportal.repository.LoanRepository;
import com.bank.branchportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class LoanService {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public List<LoanDTO> getAllLoans() {
        return loanRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<LoanDTO> getLoanById(Long id) {
        return loanRepository.findById(id)
                .map(this::toDTO);
    }

    public Optional<LoanDTO> getLoanByLoanNumber(String loanNumber) {
        return loanRepository.findByLoanNumber(loanNumber)
                .map(this::toDTO);
    }

    public List<LoanDTO> getLoansByCustomer(Long customerId) {
        return loanRepository.findByCustomerId(customerId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<LoanDTO> getLoansByStatus(String status) {
        return loanRepository.findByStatus(status).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public LoanDTO createLoan(LoanDTO loanDTO, Long createdByUserId) {
        if (loanRepository.existsByLoanNumber(loanDTO.getLoanNumber())) {
            throw new IllegalArgumentException("Loan number already exists");
        }

        Customer customer = customerRepository.findById(loanDTO.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        User createdBy = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new IllegalArgumentException("Created by user not found"));

        Loan loan = new Loan();
        loan.setLoanNumber(loanDTO.getLoanNumber());
        loan.setCustomer(customer);
        loan.setLoanType(loanDTO.getLoanType());
        loan.setPrincipalAmount(loanDTO.getPrincipalAmount());
        loan.setInterestRate(loanDTO.getInterestRate());
        loan.setTermMonths(loanDTO.getTermMonths());
        loan.setApplicationDate(loanDTO.getApplicationDate() != null ? loanDTO.getApplicationDate() : LocalDate.now());
        loan.setPurpose(loanDTO.getPurpose());
        loan.setCollateralDetails(loanDTO.getCollateralDetails());
        loan.setStatus("PENDING");
        loan.setCreatedBy(createdBy);

        // Calculate monthly payment and total amount
        calculateLoanPayments(loan);

        Loan savedLoan = loanRepository.save(loan);
        return toDTO(savedLoan);
    }

    public LoanDTO updateLoan(Long id, LoanDTO loanDTO) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        // Check for unique constraint
        if (!loan.getLoanNumber().equals(loanDTO.getLoanNumber()) &&
            loanRepository.existsByLoanNumber(loanDTO.getLoanNumber())) {
            throw new IllegalArgumentException("Loan number already exists");
        }

        loan.setLoanType(loanDTO.getLoanType());
        loan.setPrincipalAmount(loanDTO.getPrincipalAmount());
        loan.setInterestRate(loanDTO.getInterestRate());
        loan.setTermMonths(loanDTO.getTermMonths());
        loan.setPurpose(loanDTO.getPurpose());
        loan.setCollateralDetails(loanDTO.getCollateralDetails());

        // Recalculate payments if amounts changed
        calculateLoanPayments(loan);

        Loan savedLoan = loanRepository.save(loan);
        return toDTO(savedLoan);
    }

    public void approveLoan(Long id, Long approvedByUserId) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        if (!"PENDING".equals(loan.getStatus())) {
            throw new IllegalArgumentException("Loan is not in pending status");
        }

        User approvedBy = userRepository.findById(approvedByUserId)
                .orElseThrow(() -> new IllegalArgumentException("Approved by user not found"));

        loan.setStatus("APPROVED");
        loan.setApprovalDate(LocalDate.now());
        loan.setApprovedBy(approvedBy);
        loanRepository.save(loan);
    }

    public void disburseLoan(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        if (!"APPROVED".equals(loan.getStatus())) {
            throw new IllegalArgumentException("Loan must be approved before disbursement");
        }

        loan.setStatus("ACTIVE");
        loan.setDisbursementDate(LocalDate.now());
        loanRepository.save(loan);
    }

    public void rejectLoan(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        if (!"PENDING".equals(loan.getStatus())) {
            throw new IllegalArgumentException("Loan is not in pending status");
        }

        loan.setStatus("REJECTED");
        loanRepository.save(loan);
    }

    public void markAsRepaid(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        loan.setStatus("REPAID");
        loanRepository.save(loan);
    }

    public long getActiveLoanCount() {
        return loanRepository.countActiveLoans();
    }

    public BigDecimal getTotalActiveLoanAmount() {
        BigDecimal total = loanRepository.sumActiveLoanAmounts();
        return total != null ? total : BigDecimal.ZERO;
    }

    private void calculateLoanPayments(Loan loan) {
        BigDecimal principal = loan.getPrincipalAmount();
        BigDecimal rate = loan.getInterestRate().divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);
        int months = loan.getTermMonths();

        // Monthly interest rate
        BigDecimal monthlyRate = rate.divide(BigDecimal.valueOf(12), 6, RoundingMode.HALF_UP);

        // Monthly payment calculation: P * (r(1+r)^n) / ((1+r)^n - 1)
        BigDecimal numerator = principal.multiply(monthlyRate.multiply(
            (BigDecimal.ONE.add(monthlyRate)).pow(months)
        ));
        BigDecimal denominator = (BigDecimal.ONE.add(monthlyRate)).pow(months).subtract(BigDecimal.ONE);

        BigDecimal monthlyPayment = numerator.divide(denominator, 2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = monthlyPayment.multiply(BigDecimal.valueOf(months));

        loan.setMonthlyPayment(monthlyPayment);
        loan.setTotalAmount(totalAmount);
    }

    private LoanDTO toDTO(Loan loan) {
        return LoanDTO.builder()
                .id(loan.getId())
                .loanNumber(loan.getLoanNumber())
                .customerId(loan.getCustomer().getId())
                .customerName(loan.getCustomer().getFullName())
                .loanType(loan.getLoanType())
                .principalAmount(loan.getPrincipalAmount())
                .interestRate(loan.getInterestRate())
                .termMonths(loan.getTermMonths())
                .monthlyPayment(loan.getMonthlyPayment())
                .totalAmount(loan.getTotalAmount())
                .status(loan.getStatus())
                .applicationDate(loan.getApplicationDate())
                .approvalDate(loan.getApprovalDate())
                .disbursementDate(loan.getDisbursementDate())
                .purpose(loan.getPurpose())
                .collateralDetails(loan.getCollateralDetails())
                .createdBy(loan.getCreatedBy() != null ? loan.getCreatedBy().getFullName() : null)
                .approvedBy(loan.getApprovedBy() != null ? loan.getApprovedBy().getFullName() : null)
                .createdAt(loan.getCreatedAt())
                .updatedAt(loan.getUpdatedAt())
                .build();
    }
}