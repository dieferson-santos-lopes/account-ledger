package com.pismo.accountledger.domain.account.exceptions;

public class AccountAlreadyExistsException extends RuntimeException {

  public AccountAlreadyExistsException() {
    super("Account with this document_number already exists");
  }
}
