package com.pismo.accountledger.domain.account.usecases;

import com.pismo.accountledger.domain.account.entities.Account;
import com.pismo.accountledger.domain.account.models.requests.CreateAccountRequest;
import com.pismo.accountledger.domain.account.models.responses.AccountResponse;
import com.pismo.accountledger.domain.exceptions.ResourceAlreadyExistsException;
import com.pismo.accountledger.infra.account.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateAccountUseCase {

  private final AccountRepository repository;

  @Transactional
  public AccountResponse execute(CreateAccountRequest request) {
    validateDocumentNumberIsUnique(request.documentNumber());

    var account = Account.builder().documentNumber(request.documentNumber()).build();

    var saved = repository.save(account);
    return AccountResponse.from(saved);
  }

  private void validateDocumentNumberIsUnique(String documentNumber) {
    if (repository.existsByDocumentNumber(documentNumber)) {
      throw new ResourceAlreadyExistsException("Account with this document_number already exists");
    }
  }
}
