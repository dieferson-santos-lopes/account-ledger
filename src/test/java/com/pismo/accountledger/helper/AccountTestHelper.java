package com.pismo.accountledger.helper;

import com.pismo.accountledger.domain.account.entities.Account;
import com.pismo.accountledger.domain.account.models.requests.CreateAccountRequest;
import com.pismo.accountledger.domain.account.models.responses.AccountResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.util.ResourceUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccountTestHelper {

  public static final Long DEFAULT_ID = 1L;
  public static final String DEFAULT_DOCUMENT_NUMBER = "12345678900";

  @SneakyThrows
  public static String getJsonForCreateAccountRequest() {
    final var file = ResourceUtils.getFile("classpath:json/account-request.json");
    return Files.readString(file.toPath(), StandardCharsets.UTF_8);
  }

  public static CreateAccountRequest buildRequest() {
    return CreateAccountRequest.builder().documentNumber(DEFAULT_DOCUMENT_NUMBER).build();
  }

  public static Account buildAccount() {
    return Account.builder().id(DEFAULT_ID).documentNumber(DEFAULT_DOCUMENT_NUMBER).build();
  }

  public static AccountResponse buildResponse() {
    return AccountResponse.builder()
        .accountId(DEFAULT_ID)
        .documentNumber(DEFAULT_DOCUMENT_NUMBER)
        .build();
  }
}
