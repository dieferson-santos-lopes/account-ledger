package com.pismo.accountledger.domain.transaction.entities;

import com.pismo.accountledger.domain.account.entities.Account;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.*;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@EqualsAndHashCode(of = "id")
public class Transaction {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private Account account;

  @Enumerated(EnumType.STRING)
  private OperationType operationType;

  private BigDecimal amount;

  @Generated(event = EventType.INSERT)
  private OffsetDateTime eventDate;

  public static Transaction create(
      Account account, OperationType operationType, BigDecimal amount) {
    return Transaction.builder()
        .account(account)
        .operationType(operationType)
        .amount(operationType.signed(amount))
        .build();
  }
}
