package com.pismo.accountledger.domain.account.models.responses;

import com.pismo.accountledger.domain.account.entities.Account;
import lombok.Builder;

@Builder
public record AccountResponse(Long accountId, String documentNumber) {
  public static AccountResponse from(Account account) {
    return AccountResponse.builder()
        .accountId(account.getId())
        .documentNumber(account.getDocumentNumber())
        .build();
  }
}
