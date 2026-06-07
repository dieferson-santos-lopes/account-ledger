package com.pismo.accountledger.integration;

import static com.pismo.accountledger.helper.AccountTestHelper.*;
import static com.pismo.accountledger.helper.TransactionTestHelper.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.pismo.accountledger.domain.transaction.entities.OperationType;
import com.pismo.accountledger.domain.transaction.models.responses.TransactionResponse;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class TransactionRestApiIntegrationITest extends ContextTestMockDatabase {

  private static final ObjectMapper MAPPER =
      new ObjectMapper()
          .findAndRegisterModules()
          .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
          .setSerializationInclusion(JsonInclude.Include.NON_NULL);
  private static final String CONTEXT_ROOT = "/transactions";

  @Autowired private MockMvc mockMvc;

  @Test
  @Sql(
      scripts = {
        "classpath:scripts_sql/clean-database.sql",
        "classpath:scripts_sql/load-account.sql"
      })
  void shouldCreateCreditVoucherTransactionWithPositiveAmount() throws Exception {
    var jsonContent = getJsonForCreateTransactionRequest();
    var expectedResponse =
        TransactionResponse.builder()
            .transactionId(1L)
            .accountId(DEFAULT_ID)
            .operationTypeId(CREDIT_VOUCHER_ID)
            .amount(DEFAULT_AMOUNT)
            .build();
    var expectedJson = MAPPER.writeValueAsString(expectedResponse);

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isCreated())
        .andExpect(content().json(expectedJson))
        .andExpect(jsonPath("event_date").exists());
  }

  @Test
  @Sql(
      scripts = {
        "classpath:scripts_sql/clean-database.sql",
        "classpath:scripts_sql/load-account.sql"
      })
  void shouldStoreNegativeAmountForNormalPurchase() throws Exception {
    var jsonContent =
        """
        {"account_id": 1, "operation_type_id": 1, "amount": 50.00}
        """;
    var expectedResponse =
        TransactionResponse.builder()
            .transactionId(1L)
            .accountId(DEFAULT_ID)
            .operationTypeId(NORMAL_PURCHASE_ID)
            .amount(new BigDecimal("-50.00"))
            .build();
    var expectedJson = MAPPER.writeValueAsString(expectedResponse);

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isCreated())
        .andExpect(content().json(expectedJson))
        .andExpect(jsonPath("event_date").exists());
  }

  @Test
  @Sql(
      scripts = {
        "classpath:scripts_sql/clean-database.sql",
        "classpath:scripts_sql/load-account.sql"
      })
  void shouldReturnBadRequestWhenOperationTypeDoesNotExist() throws Exception {
    var jsonContent =
        """
        {"account_id": 1, "operation_type_id": 99, "amount": 50.00}
        """;

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("message").value("Invalid operation type: 99"));
  }

  @ParameterizedTest
  @EnumSource(OperationType.class)
  @Sql(
      scripts = {
        "classpath:scripts_sql/clean-database.sql",
        "classpath:scripts_sql/load-account.sql"
      })
  void shouldPersistTransactionForEveryOperationType(OperationType operationType) throws Exception {
    var jsonContent =
        """
        {"account_id": 1, "operation_type_id": %d, "amount": 25.00}
        """
            .formatted(operationType.getCode());

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("operation_type_id").value(operationType.getCode()));
  }

  @Test
  @Sql(scripts = "classpath:scripts_sql/clean-database.sql")
  void shouldReturnNotFoundWhenAccountDoesNotExist() throws Exception {
    var jsonContent =
        """
        {"account_id": 999, "operation_type_id": 4, "amount": 123.45}
        """;

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isNotFound());
  }
}
