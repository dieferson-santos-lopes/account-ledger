package com.pismo.accountledger.application.controllers;

import com.pismo.accountledger.domain.account.models.requests.CreateAccountRequest;
import com.pismo.accountledger.domain.account.models.responses.AccountResponse;
import com.pismo.accountledger.domain.account.usecases.CreateAccountUseCase;
import com.pismo.accountledger.domain.account.usecases.FindAccountUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

  private final CreateAccountUseCase createAccountUseCase;
  private final FindAccountUseCase findAccountUseCase;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public AccountResponse create(@Valid @RequestBody CreateAccountRequest request) {
    return createAccountUseCase.execute(request);
  }

  @GetMapping("/{accountId}")
  public AccountResponse findById(@PathVariable Long accountId) {
    return findAccountUseCase.execute(accountId);
  }
}
