package com.pismo.accountledger.domain.transaction.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import com.pismo.accountledger.domain.exceptions.InvalidOperationException;
import com.pismo.accountledger.domain.exceptions.ResourceNotFoundException;
import com.pismo.accountledger.domain.transaction.entities.OperationType;
import com.pismo.accountledger.domain.transaction.entities.Transaction;
import com.pismo.accountledger.domain.transaction.models.requests.CreateTransactionRequest;
import com.pismo.accountledger.domain.transaction.models.responses.TransactionResponse;
import com.pismo.accountledger.helper.AccountTestHelper;
import com.pismo.accountledger.helper.TransactionTestHelper;
import com.pismo.accountledger.infra.account.repositories.AccountRepository;
import com.pismo.accountledger.infra.transaction.repositories.TransactionRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateTransactionUseCaseTest {
  @InjectMocks private CreateTransactionUseCase useCase;
  @Mock private AccountRepository accountRepository;
  @Mock private TransactionRepository transactionRepository;

  @ParameterizedTest
  @EnumSource(value = OperationType.class, names = "CREDIT_VOUCHER", mode = EnumSource.Mode.EXCLUDE)
  void shouldNegateAmountForDebitOperations(OperationType operationType) {
    var request =
        CreateTransactionRequest.builder()
            .operationTypeId(operationType.getCode())
            .accountId(AccountTestHelper.DEFAULT_ID)
            .amount(new BigDecimal("50.00"))
            .build();

    var expectedResponse =
        TransactionResponse.builder()
            .accountId(AccountTestHelper.DEFAULT_ID)
            .operationTypeId(operationType.getCode())
            .amount(new BigDecimal("-50.00"))
            .build();

    given(accountRepository.findById(AccountTestHelper.DEFAULT_ID))
        .willReturn(Optional.of(AccountTestHelper.buildAccount()));
    given(transactionRepository.save(any(Transaction.class)))
        .willAnswer(invocation -> invocation.getArgument(0));

    var response = useCase.execute(request);

    assertThat(response).usingRecursiveComparison().isEqualTo(expectedResponse);
  }

  @Test
  void shouldKeepAmountPositiveForCreditVoucher() {
    var request =
        CreateTransactionRequest.builder()
            .operationTypeId(TransactionTestHelper.CREDIT_VOUCHER_ID)
            .accountId(AccountTestHelper.DEFAULT_ID)
            .amount(new BigDecimal("50.00"))
            .build();

    var expectedResponse =
        TransactionResponse.builder()
            .accountId(AccountTestHelper.DEFAULT_ID)
            .operationTypeId(TransactionTestHelper.CREDIT_VOUCHER_ID)
            .amount(new BigDecimal("50.00"))
            .build();

    given(accountRepository.findById(AccountTestHelper.DEFAULT_ID))
        .willReturn(Optional.of(AccountTestHelper.buildAccount()));
    given(transactionRepository.save(any(Transaction.class)))
        .willAnswer(invocation -> invocation.getArgument(0));

    var response = useCase.execute(request);

    assertThat(response).usingRecursiveComparison().isEqualTo(expectedResponse);
  }

  @Test
  void shouldThrowWhenAccountDoesNotExist() {
    var request = TransactionTestHelper.buildNormalPurchaseRequest();

    given(accountRepository.findById(AccountTestHelper.DEFAULT_ID)).willReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> useCase.execute(request));

    then(transactionRepository).shouldHaveNoInteractions();
  }

  @Test
  void shouldThrowWhenOperationTypeIsInvalid() {
    var request =
        new CreateTransactionRequest(AccountTestHelper.DEFAULT_ID, 99, new BigDecimal("50.00"));

    assertThrows(InvalidOperationException.class, () -> useCase.execute(request));

    then(transactionRepository).shouldHaveNoInteractions();
  }
}
