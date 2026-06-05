package com.pismo.accountledger.domain.transaction.models.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record CreateTransactionRequest(
    @NotNull Long accountId,
    @NotNull Integer operationTypeId,
    @NotNull @Positive BigDecimal amount) {}
