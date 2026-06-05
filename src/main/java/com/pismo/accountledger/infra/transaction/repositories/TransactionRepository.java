package com.pismo.accountledger.infra.transaction.repositories;

import com.pismo.accountledger.domain.transaction.entities.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {}
