package com.pismo.accountledger.domain.transaction.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.pismo.accountledger.domain.transaction.exceptions.InvalidOperationTypeException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum OperationType {
  NORMAL_PURCHASE(1, false),
  INSTALLMENT_PURCHASE(2, false),
  WITHDRAWAL(3, false),
  CREDIT_VOUCHER(4, true);

  private static final Map<Integer, OperationType> BY_CODE =
      Arrays.stream(values())
          .collect(Collectors.toUnmodifiableMap(OperationType::getCode, Function.identity()));

  @Getter @JsonValue private final int code;
  private final boolean credit;

  public BigDecimal signed(BigDecimal amount) {
    return credit ? amount : amount.negate();
  }

  @JsonCreator
  public static OperationType fromCode(int code) {
    var type = BY_CODE.get(code);
    if (type == null) {
      throw new InvalidOperationTypeException(code);
    }
    return type;
  }
}
