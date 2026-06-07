package com.pismo.accountledger.helper;

import com.pismo.accountledger.domain.transaction.entities.OperationType;
import com.pismo.accountledger.domain.transaction.models.requests.CreateTransactionRequest;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.util.ResourceUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TransactionTestHelper {
  public static final Integer NORMAL_PURCHASE_ID = OperationType.NORMAL_PURCHASE.getCode();
  public static final Integer CREDIT_VOUCHER_ID = OperationType.CREDIT_VOUCHER.getCode();
  public static final BigDecimal DEFAULT_AMOUNT = new BigDecimal("123.45");

  @SneakyThrows
  public static String getJsonForCreateTransactionRequest() {
    final var file = ResourceUtils.getFile("classpath:json/transaction-request.json");
    return Files.readString(file.toPath(), StandardCharsets.UTF_8);
  }

  public static CreateTransactionRequest buildNormalPurchaseRequest() {
    return CreateTransactionRequest.builder()
        .accountId(AccountTestHelper.DEFAULT_ID)
        .operationTypeId(OperationType.NORMAL_PURCHASE)
        .amount(DEFAULT_AMOUNT)
        .build();
  }
}
