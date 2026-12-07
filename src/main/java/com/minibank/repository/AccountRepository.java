package com.minibank.repository;

import com.minibank.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByClientId(Long clientId);
    Optional<Account> findByAccountNumber(String accountNumber);

    @Query("SELECT DISTINCT a FROM Account a JOIN FETCH a.client WHERE a.client.id = :clientId")
    List<Account> findByClientIdWithClient(@Param("clientId") Long clientId);
}
