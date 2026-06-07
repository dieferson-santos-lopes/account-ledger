package com.pismo.accountledger.domain.account.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import com.pismo.accountledger.domain.account.entities.Account;
import com.pismo.accountledger.domain.account.exceptions.AccountAlreadyExistsException;
import com.pismo.accountledger.helper.AccountTestHelper;
import com.pismo.accountledger.infra.account.repositories.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateAccountUseCaseTest {
  @InjectMocks private CreateAccountUseCase useCase;
  @Mock private AccountRepository repository;
  @Captor private ArgumentCaptor<Account> accountCaptor;

  @Test
  void shouldCreateAccountWhenDocumentNumberIsUnique() {
    var request = AccountTestHelper.buildRequest();

    given(repository.existsByDocumentNumber(AccountTestHelper.DEFAULT_DOCUMENT_NUMBER))
        .willReturn(false);
    given(repository.save(accountCaptor.capture())).willReturn(AccountTestHelper.buildAccount());

    var response = useCase.execute(request);

    assertThat(accountCaptor.getValue().getDocumentNumber())
        .isEqualTo(AccountTestHelper.DEFAULT_DOCUMENT_NUMBER);
    assertThat(response.accountId()).isEqualTo(AccountTestHelper.DEFAULT_ID);
    assertThat(response.documentNumber()).isEqualTo(AccountTestHelper.DEFAULT_DOCUMENT_NUMBER);
  }

  @Test
  void shouldThrowWhenDocumentNumberAlreadyExists() {
    var request = AccountTestHelper.buildRequest();

    given(repository.existsByDocumentNumber(AccountTestHelper.DEFAULT_DOCUMENT_NUMBER))
        .willReturn(true);

    assertThrows(AccountAlreadyExistsException.class, () -> useCase.execute(request));

    then(repository).should(never()).save(any(Account.class));
  }
}
