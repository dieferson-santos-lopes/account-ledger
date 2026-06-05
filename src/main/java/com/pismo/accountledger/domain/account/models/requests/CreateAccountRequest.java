package com.pismo.accountledger.domain.account.models.requests;

import com.pismo.accountledger.domain.account.AccountConstraints;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

@Builder
public record CreateAccountRequest(
    @NotBlank
        @Pattern(
            regexp = AccountConstraints.DOCUMENT_NUMBER_REGEX,
            message = AccountConstraints.DOCUMENT_NUMBER_MESSAGE)
        String documentNumber) {}
