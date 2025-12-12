package com.bank.branchportal.repository;

import com.bank.branchportal.entity.AccountType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountTypeRepository extends JpaRepository<AccountType, Long> {

    Optional<AccountType> findByCode(String code);

    boolean existsByCode(String code);
}