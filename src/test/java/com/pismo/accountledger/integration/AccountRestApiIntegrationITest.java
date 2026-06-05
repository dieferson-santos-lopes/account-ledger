package com.pismo.accountledger.integration;

import static com.pismo.accountledger.helper.AccountTestHelper.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class AccountRestApiIntegrationITest extends ContextTestMockDatabase {

  private static final ObjectMapper MAPPER =
      new ObjectMapper()
          .findAndRegisterModules()
          .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
  private static final String CONTEXT_ROOT = "/accounts";

  @Autowired private MockMvc mockMvc;

  @Test
  @Sql(scripts = "classpath:scripts_sql/clean-database.sql")
  void shouldCreateAccount() throws Exception {
    var jsonContent = getJsonForCreateAccountRequest();
    var response = buildResponse();
    var expectedJson = MAPPER.writeValueAsString(response);

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isCreated())
        .andExpect(content().json(expectedJson));
  }

  @Test
  @Sql(
      scripts = {
        "classpath:scripts_sql/clean-database.sql",
        "classpath:scripts_sql/load-account.sql"
      })
  void shouldReturnConflictOnDuplicateDocument() throws Exception {
    var jsonContent = getJsonForCreateAccountRequest();

    mockMvc
        .perform(post(CONTEXT_ROOT).contentType(MediaType.APPLICATION_JSON).content(jsonContent))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("message").value("Account with this document_number already exists"));
  }

  @Test
  @Sql(
      scripts = {
        "classpath:scripts_sql/clean-database.sql",
        "classpath:scripts_sql/load-account.sql"
      })
  void shouldFindAccountById() throws Exception {
    var expectedJson = MAPPER.writeValueAsString(buildResponse());

    mockMvc
        .perform(get(CONTEXT_ROOT + "/{accountId}", DEFAULT_ID))
        .andExpect(status().isOk())
        .andExpect(content().json(expectedJson));
  }

  @Test
  @Sql(scripts = "classpath:scripts_sql/clean-database.sql")
  void shouldReturnNotFoundWhenAccountDoesNotExist() throws Exception {
    mockMvc.perform(get(CONTEXT_ROOT + "/{accountId}", 999)).andExpect(status().isNotFound());
  }
}
