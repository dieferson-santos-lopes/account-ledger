package com.pismo.accountledger.domain.account.exceptions;

public class AccountNotFoundException extends RuntimeException {

  public AccountNotFoundException(Long accountId) {
    super("Account " + accountId + " not found");
  }
}
