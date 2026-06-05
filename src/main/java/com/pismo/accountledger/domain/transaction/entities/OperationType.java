package com.pismo.accountledger.domain.transaction.entities;

import com.pismo.accountledger.domain.exceptions.InvalidOperationException;
import java.math.BigDecimal;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum OperationType {
  NORMAL_PURCHASE(1, false),
  INSTALLMENT_PURCHASE(2, false),
  WITHDRAWAL(3, false),
  CREDIT_VOUCHER(4, true);

  @Getter private final int code;
  private final boolean credit;

  public BigDecimal signed(BigDecimal amount) {
    return credit ? amount : amount.negate();
  }

  public static OperationType fromCode(int code) {
    return Arrays.stream(values())
        .filter(type -> type.code == code)
        .findFirst()
        .orElseThrow(() -> new InvalidOperationException("Invalid operation type: " + code));
  }
}
