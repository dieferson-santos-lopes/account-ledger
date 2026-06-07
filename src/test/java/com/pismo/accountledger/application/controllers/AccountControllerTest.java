package com.pismo.accountledger.application.controllers;

import static com.pismo.accountledger.helper.AccountTestHelper.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.pismo.accountledger.domain.account.AccountConstraints;
import com.pismo.accountledger.domain.account.exceptions.AccountNotFoundException;
import com.pismo.accountledger.domain.account.models.requests.CreateAccountRequest;
import com.pismo.accountledger.domain.account.usecases.CreateAccountUseCase;
import com.pismo.accountledger.domain.account.usecases.FindAccountUseCase;
import com.pismo.accountledger.infra.handlers.GlobalExceptionHandler;
import java.sql.SQLException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {
  @InjectMocks private AccountController controller;
  @Mock private CreateAccountUseCase createAccountUseCase;
  @Mock private FindAccountUseCase findAccountUseCase;
  @Captor private ArgumentCaptor<CreateAccountRequest> requestCaptor;

  private static final ObjectMapper MAPPER =
      new ObjectMapper()
          .findAndRegisterModules()
          .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
  private static final String CONTEXT_ROOT = "/accounts";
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
  void shouldFindAccountById() throws Exception {
    var account = buildResponse();
    var expectedJson = MAPPER.writeValueAsString(account);

    given(findAccountUseCase.execute(account.accountId())).willReturn(account);

    mockMvc
        .perform(get(CONTEXT_ROOT + "/{accountId}", account.accountId()))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(expectedJson));
  }

  @Test
  void shouldReturnNotFoundWhenAccountDoesNotExist() throws Exception {
    given(findAccountUseCase.execute(999L)).willThrow(new AccountNotFoundException(999L));

    mockMvc
        .perform(get(CONTEXT_ROOT + "/{accountId}", 999L))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("message").value("Account 999 not found"));
  }

  @Test
  void shouldCreateAccount() throws Exception {
    var jsonContent = getJsonForCreateAccountRequest();
    var response = buildResponse();
    var expectedJson = MAPPER.writeValueAsString(response);

    given(createAccountUseCase.execute(any(CreateAccountRequest.class))).willReturn(response);

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isCreated())
        .andExpect(content().json(expectedJson));

    then(createAccountUseCase).should().execute(requestCaptor.capture());
    assertThat(requestCaptor.getValue().documentNumber()).isEqualTo(DEFAULT_DOCUMENT_NUMBER);
  }

  @Test
  void shouldReturnConflictWhenUniqueConstraintIsViolated() throws Exception {
    var jsonContent = getJsonForCreateAccountRequest();

    given(createAccountUseCase.execute(any(CreateAccountRequest.class)))
        .willThrow(uniqueConstraintViolation());

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("message").value("Resource conflicts with existing data"));
  }

  @Test
  void shouldReturnInternalErrorWhenConstraintIsNotUnique() throws Exception {
    var jsonContent = getJsonForCreateAccountRequest();

    given(createAccountUseCase.execute(any(CreateAccountRequest.class)))
        .willThrow(checkConstraintViolation());

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("message").value("Unexpected error"));
  }

  @Test
  void shouldReturnInternalErrorWhenUnexpectedExceptionOccurs() throws Exception {
    given(findAccountUseCase.execute(1L)).willThrow(new RuntimeException("boom"));

    mockMvc
        .perform(get(CONTEXT_ROOT + "/{accountId}", 1L))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("message").value("Unexpected error"));
  }

  @Test
  void shouldRejectDocumentNumberWithInvalidLength() throws Exception {
    var jsonContent = "{\"document_number\":\"1234567890\"}";

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("message").value("Validation failed"))
        .andExpect(
            jsonPath("details[0]")
                .value("documentNumber: " + AccountConstraints.DOCUMENT_NUMBER_MESSAGE));

    then(createAccountUseCase).shouldHaveNoInteractions();
  }

  @Test
  void shouldRejectBlankDocumentNumber() throws Exception {
    var jsonContent = "{\"document_number\":\"\"}";

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isBadRequest());

    then(createAccountUseCase).shouldHaveNoInteractions();
  }

  private static DataIntegrityViolationException uniqueConstraintViolation() {
    return new DataIntegrityViolationException(
        "could not execute statement",
        new ConstraintViolationException(
            "duplicate key value", new SQLException(), "uk_account_document_number"));
  }

  private static DataIntegrityViolationException checkConstraintViolation() {
    return new DataIntegrityViolationException(
        "could not execute statement",
        new ConstraintViolationException(
            "check constraint violated", new SQLException(), "chk_transaction_amount_sign"));
  }
}
