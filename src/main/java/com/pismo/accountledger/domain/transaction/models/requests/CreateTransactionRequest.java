package com.pismo.accountledger.domain.transaction.models.requests;

import com.pismo.accountledger.domain.transaction.entities.OperationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record CreateTransactionRequest(
    @NotNull Long accountId,
    @NotNull OperationType operationTypeId,
    @NotNull @Positive BigDecimal amount) {}
