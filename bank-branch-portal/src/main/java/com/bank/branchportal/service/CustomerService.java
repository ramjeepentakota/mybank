package com.bank.branchportal.service;

import com.bank.branchportal.dto.CustomerDTO;
import com.bank.branchportal.entity.Customer;
import com.bank.branchportal.entity.User;
import com.bank.branchportal.repository.CustomerRepository;
import com.bank.branchportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<CustomerDTO> getCustomerById(Long id) {
        return customerRepository.findById(id)
                .map(this::toDTO);
    }

    public Optional<CustomerDTO> getCustomerByCustomerNumber(String customerNumber) {
        return customerRepository.findByCustomerNumber(customerNumber)
                .map(this::toDTO);
    }

    public CustomerDTO createCustomer(CustomerDTO customerDTO, Long createdByUserId) {
        if (customerRepository.existsByCustomerNumber(customerDTO.getCustomerNumber())) {
            throw new IllegalArgumentException("Customer number already exists");
        }
        if (customerRepository.existsByEmail(customerDTO.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User createdBy = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new IllegalArgumentException("Created by user not found"));

        Customer customer = new Customer();
        customer.setCustomerNumber(customerDTO.getCustomerNumber());
        customer.setFirstName(customerDTO.getFirstName());
        customer.setLastName(customerDTO.getLastName());
        customer.setDateOfBirth(customerDTO.getDateOfBirth());
        customer.setGender(customerDTO.getGender());
        customer.setEmail(customerDTO.getEmail());
        customer.setPhone(customerDTO.getPhone());
        customer.setAddressLine1(customerDTO.getAddressLine1());
        customer.setAddressLine2(customerDTO.getAddressLine2());
        customer.setCity(customerDTO.getCity());
        customer.setState(customerDTO.getState());
        customer.setPostalCode(customerDTO.getPostalCode());
        customer.setCountry(customerDTO.getCountry());
        customer.setNationality(customerDTO.getNationality());
        customer.setOccupation(customerDTO.getOccupation());
        customer.setAnnualIncome(customerDTO.getAnnualIncome());
        customer.setMaritalStatus(customerDTO.getMaritalStatus());
        customer.setKycStatus("PENDING");
        customer.setRiskScore(BigDecimal.ZERO);
        customer.setIsActive(true);
        customer.setCreatedBy(createdBy);

        Customer savedCustomer = customerRepository.save(customer);
        return toDTO(savedCustomer);
    }

    public CustomerDTO updateCustomer(Long id, CustomerDTO customerDTO) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        // Check for unique constraints
        if (!customer.getCustomerNumber().equals(customerDTO.getCustomerNumber()) &&
            customerRepository.existsByCustomerNumber(customerDTO.getCustomerNumber())) {
            throw new IllegalArgumentException("Customer number already exists");
        }
        if (!customer.getEmail().equals(customerDTO.getEmail()) &&
            customerRepository.existsByEmail(customerDTO.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        customer.setFirstName(customerDTO.getFirstName());
        customer.setLastName(customerDTO.getLastName());
        customer.setDateOfBirth(customerDTO.getDateOfBirth());
        customer.setGender(customerDTO.getGender());
        customer.setPhone(customerDTO.getPhone());
        customer.setAddressLine1(customerDTO.getAddressLine1());
        customer.setAddressLine2(customerDTO.getAddressLine2());
        customer.setCity(customerDTO.getCity());
        customer.setState(customerDTO.getState());
        customer.setPostalCode(customerDTO.getPostalCode());
        customer.setCountry(customerDTO.getCountry());
        customer.setNationality(customerDTO.getNationality());
        customer.setOccupation(customerDTO.getOccupation());
        customer.setAnnualIncome(customerDTO.getAnnualIncome());
        customer.setMaritalStatus(customerDTO.getMaritalStatus());
        customer.setIsActive(customerDTO.getIsActive());

        Customer savedCustomer = customerRepository.save(customer);
        return toDTO(savedCustomer);
    }

    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new IllegalArgumentException("Customer not found");
        }
        customerRepository.deleteById(id);
    }

    public void updateKycStatus(Long customerId, String kycStatus, Long approvedByUserId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        User approvedBy = userRepository.findById(approvedByUserId)
                .orElseThrow(() -> new IllegalArgumentException("Approved by user not found"));

        customer.setKycStatus(kycStatus);
        customer.setApprovedBy(approvedBy);
        customerRepository.save(customer);
    }

    public void updateRiskScore(Long customerId, BigDecimal riskScore) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        customer.setRiskScore(riskScore);
        customerRepository.save(customer);
    }

    public List<CustomerDTO> getCustomersByKycStatus(String kycStatus) {
        return customerRepository.findByKycStatus(kycStatus).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<CustomerDTO> getHighRiskCustomers(double minScore) {
        return customerRepository.findHighRiskCustomers(minScore).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public long getApprovedCustomerCount() {
        return customerRepository.countApprovedCustomers();
    }

    public long getActiveCustomerCount() {
        return customerRepository.countActiveCustomers();
    }

    private CustomerDTO toDTO(Customer customer) {
        return CustomerDTO.builder()
                .id(customer.getId())
                .customerNumber(customer.getCustomerNumber())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .dateOfBirth(customer.getDateOfBirth())
                .gender(customer.getGender())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .addressLine1(customer.getAddressLine1())
                .addressLine2(customer.getAddressLine2())
                .city(customer.getCity())
                .state(customer.getState())
                .postalCode(customer.getPostalCode())
                .country(customer.getCountry())
                .nationality(customer.getNationality())
                .occupation(customer.getOccupation())
                .annualIncome(customer.getAnnualIncome())
                .maritalStatus(customer.getMaritalStatus())
                .kycStatus(customer.getKycStatus())
                .riskScore(customer.getRiskScore())
                .isActive(customer.getIsActive())
                .createdBy(customer.getCreatedBy() != null ? customer.getCreatedBy().getFullName() : null)
                .approvedBy(customer.getApprovedBy() != null ? customer.getApprovedBy().getFullName() : null)
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}