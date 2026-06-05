package com.pismo.accountledger.application.controllers;

import com.pismo.accountledger.domain.transaction.models.requests.CreateTransactionRequest;
import com.pismo.accountledger.domain.transaction.models.responses.TransactionResponse;
import com.pismo.accountledger.domain.transaction.usecases.CreateTransactionUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

  private final CreateTransactionUseCase createTransactionUseCase;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TransactionResponse create(@Valid @RequestBody CreateTransactionRequest request) {
    return createTransactionUseCase.execute(request);
  }
}
