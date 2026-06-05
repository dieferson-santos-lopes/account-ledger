package com.pismo.accountledger.application.controllers;

import static com.pismo.accountledger.helper.AccountTestHelper.*;
import static com.pismo.accountledger.helper.TransactionTestHelper.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.pismo.accountledger.domain.exceptions.InvalidOperationException;
import com.pismo.accountledger.domain.exceptions.ResourceNotFoundException;
import com.pismo.accountledger.domain.transaction.models.requests.CreateTransactionRequest;
import com.pismo.accountledger.domain.transaction.models.responses.TransactionResponse;
import com.pismo.accountledger.domain.transaction.usecases.CreateTransactionUseCase;
import com.pismo.accountledger.infra.handlers.GlobalExceptionHandler;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {
  @InjectMocks private TransactionController controller;
  @Mock private CreateTransactionUseCase createTransactionUseCase;
  @Captor private ArgumentCaptor<CreateTransactionRequest> requestCaptor;

  private static final ObjectMapper MAPPER =
      new ObjectMapper()
          .findAndRegisterModules()
          .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
  private static final String CONTEXT_ROOT = "/transactions";
  private MockMvc mockMvc;

  @BeforeEach
  void setup() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new GlobalExceptionHandler())
            .setMessageConverters(new MappingJackson2HttpMessageConverter(MAPPER))
            .build();
  }

  @Test
  void shouldCreateTransaction() throws Exception {
    var jsonContent = getJsonForCreateTransactionRequest();
    var response =
        TransactionResponse.builder()
            .transactionId(10L)
            .accountId(DEFAULT_ID)
            .operationTypeId(CREDIT_VOUCHER_ID)
            .amount(DEFAULT_AMOUNT)
            .eventDate(OffsetDateTime.now())
            .build();
    var expectedJson = MAPPER.writeValueAsString(response);

    given(createTransactionUseCase.execute(any(CreateTransactionRequest.class)))
        .willReturn(response);

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isCreated())
        .andExpect(content().json(expectedJson));

    then(createTransactionUseCase).should().execute(requestCaptor.capture());
    assertThat(requestCaptor.getValue())
        .extracting("accountId", "operationTypeId")
        .containsExactly(DEFAULT_ID, CREDIT_VOUCHER_ID);
  }

  @Test
  void shouldReturnNotFoundWhenAccountDoesNotExist() throws Exception {
    var jsonContent =
        """
        {"account_id": 999, "operation_type_id": 4, "amount": 123.45}
        """;

    given(createTransactionUseCase.execute(any(CreateTransactionRequest.class)))
        .willThrow(new ResourceNotFoundException("Account 999 not found"));

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("message").value("Account 999 not found"));
  }

  @Test
  void shouldReturnBadRequestWhenOperationTypeDoesNotExist() throws Exception {
    var jsonContent =
        """
        {"account_id": 1, "operation_type_id": 99, "amount": 50.00}
        """;

    given(createTransactionUseCase.execute(any(CreateTransactionRequest.class)))
        .willThrow(new InvalidOperationException("Invalid operation type: 99"));

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("message").value("Invalid operation type: 99"));
  }

  @Test
  void shouldRejectNonPositiveAmount() throws Exception {
    var jsonContent =
        """
        {"account_id": 1, "operation_type_id": 1, "amount": -50.00}
        """;

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("message").value("Validation failed"));

    then(createTransactionUseCase).shouldHaveNoInteractions();
  }

  @Test
  void shouldRejectRequestWithMissingFields() throws Exception {
    var jsonContent =
        """
        {"amount": 50.00}
        """;

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isBadRequest());

    then(createTransactionUseCase).shouldHaveNoInteractions();
  }
}
