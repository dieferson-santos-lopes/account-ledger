package com.pismo.accountledger.domain.transaction.usecases;

import com.pismo.accountledger.domain.exceptions.ResourceNotFoundException;
import com.pismo.accountledger.domain.transaction.entities.OperationType;
import com.pismo.accountledger.domain.transaction.entities.Transaction;
import com.pismo.accountledger.domain.transaction.models.requests.CreateTransactionRequest;
import com.pismo.accountledger.domain.transaction.models.responses.TransactionResponse;
import com.pismo.accountledger.infra.account.repositories.AccountRepository;
import com.pismo.accountledger.infra.transaction.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateTransactionUseCase {

  private final AccountRepository accountRepository;
  private final TransactionRepository transactionRepository;

  @Transactional
  public TransactionResponse execute(CreateTransactionRequest request) {
    var operationType = OperationType.fromCode(request.operationTypeId());

    var account =
        accountRepository
            .findById(request.accountId())
            .orElseThrow(
                () ->
                    new ResourceNotFoundException("Account " + request.accountId() + " not found"));

    var amount = operationType.signed(request.amount());
    var transaction =
        Transaction.builder().account(account).operationType(operationType).amount(amount).build();

    var saved = transactionRepository.save(transaction);
    return TransactionResponse.from(saved);
  }
}
