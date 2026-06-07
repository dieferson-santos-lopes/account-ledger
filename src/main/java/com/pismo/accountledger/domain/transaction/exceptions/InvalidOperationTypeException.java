package com.pismo.accountledger.domain.transaction.exceptions;

public class InvalidOperationTypeException extends RuntimeException {

  public InvalidOperationTypeException(int code) {
    super("Invalid operation type: " + code);
  }
}
