package com.pismo.accountledger.domain.account.usecases;

import com.pismo.accountledger.domain.account.models.responses.AccountResponse;
import com.pismo.accountledger.domain.exceptions.ResourceNotFoundException;
import com.pismo.accountledger.infra.account.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindAccountUseCase {

  private final AccountRepository repository;

  @Transactional(readOnly = true)
  public AccountResponse execute(Long accountId) {
    return repository
        .findById(accountId)
        .map(AccountResponse::from)
        .orElseThrow(() -> new ResourceNotFoundException("Account " + accountId + " not found"));
  }
}
