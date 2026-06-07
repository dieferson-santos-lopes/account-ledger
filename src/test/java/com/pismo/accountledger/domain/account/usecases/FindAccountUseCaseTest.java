package com.pismo.accountledger.domain.account.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;

import com.pismo.accountledger.domain.account.exceptions.AccountNotFoundException;
import com.pismo.accountledger.helper.AccountTestHelper;
import com.pismo.accountledger.infra.account.repositories.AccountRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FindAccountUseCaseTest {
  @InjectMocks private FindAccountUseCase useCase;
  @Mock private AccountRepository repository;

  @Test
  void shouldReturnAccountResponseWhenAccountExists() {
    given(repository.findById(AccountTestHelper.DEFAULT_ID))
        .willReturn(Optional.of(AccountTestHelper.buildAccount()));

    var response = useCase.execute(AccountTestHelper.DEFAULT_ID);

    assertThat(response.accountId()).isEqualTo(AccountTestHelper.DEFAULT_ID);
    assertThat(response.documentNumber()).isEqualTo(AccountTestHelper.DEFAULT_DOCUMENT_NUMBER);
  }

  @Test
  void shouldThrowWhenAccountDoesNotExist() {
    var accountId = 999L;
    given(repository.findById(accountId)).willReturn(Optional.empty());

    assertThrows(AccountNotFoundException.class, () -> useCase.execute(accountId));
  }
}
