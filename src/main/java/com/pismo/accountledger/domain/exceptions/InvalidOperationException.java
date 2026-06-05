package com.pismo.accountledger.domain.exceptions;

public class InvalidOperationException extends RuntimeException {

  public InvalidOperationException(String message) {
    super(message);
  }
}
