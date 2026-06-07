package com.pismo.accountledger.domain.transaction.entities;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.pismo.accountledger.domain.transaction.exceptions.InvalidOperationTypeException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OperationTypeTest {

  @Test
  void shouldKeepAmountPositiveForCreditVoucher() {
    assertThat(OperationType.CREDIT_VOUCHER.signed(new BigDecimal("123.45")))
        .isEqualByComparingTo("123.45");
  }

  @Test
  void shouldNegateAmountForNonCreditOperations() {
    var amount = new BigDecimal("50.00");

    assertThat(OperationType.NORMAL_PURCHASE.signed(amount)).isEqualByComparingTo("-50.00");
    assertThat(OperationType.INSTALLMENT_PURCHASE.signed(amount)).isEqualByComparingTo("-50.00");
    assertThat(OperationType.WITHDRAWAL.signed(amount)).isEqualByComparingTo("-50.00");
  }

  @Test
  void shouldResolveOperationTypeFromCode() {
    assertThat(OperationType.fromCode(1)).isEqualTo(OperationType.NORMAL_PURCHASE);
    assertThat(OperationType.fromCode(2)).isEqualTo(OperationType.INSTALLMENT_PURCHASE);
    assertThat(OperationType.fromCode(3)).isEqualTo(OperationType.WITHDRAWAL);
    assertThat(OperationType.fromCode(4)).isEqualTo(OperationType.CREDIT_VOUCHER);
  }

  @Test
  void shouldThrowWhenCodeIsInvalid() {
    assertThrows(InvalidOperationTypeException.class, () -> OperationType.fromCode(99));
  }
}
