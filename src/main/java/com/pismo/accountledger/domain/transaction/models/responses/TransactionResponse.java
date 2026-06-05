package com.pismo.accountledger.domain.transaction.models.responses;

import com.pismo.accountledger.domain.transaction.entities.Transaction;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Builder;

@Builder
public record TransactionResponse(
    Long transactionId,
    Long accountId,
    Integer operationTypeId,
    BigDecimal amount,
    OffsetDateTime eventDate) {
  public static TransactionResponse from(Transaction transaction) {
    return TransactionResponse.builder()
        .transactionId(transaction.getId())
        .accountId(transaction.getAccount().getId())
        .operationTypeId(transaction.getOperationType().getCode())
        .amount(transaction.getAmount())
        .eventDate(transaction.getEventDate())
        .build();
  }
}
