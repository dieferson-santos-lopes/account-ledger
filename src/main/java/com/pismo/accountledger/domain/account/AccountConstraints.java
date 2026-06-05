package com.pismo.accountledger.domain.account;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccountConstraints {
  public static final String DOCUMENT_NUMBER_REGEX = "\\d{11}|[A-Z0-9]{12}\\d{2}";

  public static final String DOCUMENT_NUMBER_MESSAGE =
      "documentNumber must be a CPF (11 digits) or CNPJ (14 positions), without special characters";
}
