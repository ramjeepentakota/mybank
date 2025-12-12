package com.bank.branchportal.controller;

import com.bank.branchportal.dto.CustomerDTO;
import com.bank.branchportal.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Management", description = "APIs for managing customers and KYC")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Get all customers", description = "Retrieve a list of all customers")
    public ResponseEntity<List<CustomerDTO>> getAllCustomers() {
        List<CustomerDTO> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Get customer by ID", description = "Retrieve a specific customer by their ID")
    public ResponseEntity<CustomerDTO> getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Get customer by number", description = "Retrieve a customer by their customer number")
    public ResponseEntity<CustomerDTO> getCustomerByNumber(@RequestParam String customerNumber) {
        return customerService.getCustomerByCustomerNumber(customerNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Create new customer", description = "Create a new customer profile")
    public ResponseEntity<CustomerDTO> createCustomer(@RequestBody CustomerDTO customerDTO, Authentication authentication) {
        // Extract user ID from authentication - this would need proper implementation
        Long createdByUserId = 1L; // Placeholder - implement proper user extraction
        CustomerDTO createdCustomer = customerService.createCustomer(customerDTO, createdByUserId);
        return ResponseEntity.ok(createdCustomer);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Update customer", description = "Update an existing customer's information")
    public ResponseEntity<CustomerDTO> updateCustomer(@PathVariable Long id, @RequestBody CustomerDTO customerDTO) {
        CustomerDTO updatedCustomer = customerService.updateCustomer(id, customerDTO);
        return ResponseEntity.ok(updatedCustomer);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete customer", description = "Delete a customer profile")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/kyc-status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "Update KYC status", description = "Update the KYC status of a customer")
    public ResponseEntity<Void> updateKycStatus(
            @PathVariable Long id,
            @RequestParam String kycStatus,
            Authentication authentication) {
        // Extract user ID from authentication
        Long approvedByUserId = 1L; // Placeholder
        customerService.updateKycStatus(id, kycStatus, approvedByUserId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/risk-score")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "Update risk score", description = "Update the risk score of a customer")
    public ResponseEntity<Void> updateRiskScore(@PathVariable Long id, @RequestParam java.math.BigDecimal riskScore) {
        customerService.updateRiskScore(id, riskScore);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/kyc-status/{status}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OFFICER')")
    @Operation(summary = "Get customers by KYC status", description = "Retrieve customers filtered by KYC status")
    public ResponseEntity<List<CustomerDTO>> getCustomersByKycStatus(@PathVariable String status) {
        List<CustomerDTO> customers = customerService.getCustomersByKycStatus(status);
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/high-risk")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "Get high risk customers", description = "Retrieve customers with high risk scores")
    public ResponseEntity<List<CustomerDTO>> getHighRiskCustomers(@RequestParam(defaultValue = "70") double minScore) {
        List<CustomerDTO> customers = customerService.getHighRiskCustomers(minScore);
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/stats/approved-count")
    @Operation(summary = "Get approved customer count", description = "Get the count of customers with approved KYC")
    public ResponseEntity<Long> getApprovedCustomerCount() {
        long count = customerService.getApprovedCustomerCount();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/stats/active-count")
    @Operation(summary = "Get active customer count", description = "Get the count of active customers")
    public ResponseEntity<Long> getActiveCustomerCount() {
        long count = customerService.getActiveCustomerCount();
        return ResponseEntity.ok(count);
    }
}