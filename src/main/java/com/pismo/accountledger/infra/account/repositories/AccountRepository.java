package com.pismo.accountledger.infra.account.repositories;

import com.pismo.accountledger.domain.account.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

  boolean existsByDocumentNumber(String documentNumber);
}
