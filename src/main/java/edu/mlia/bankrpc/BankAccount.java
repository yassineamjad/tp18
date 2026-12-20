package edu.mlia.bankrpc;

import edu.mlia.bankrpc.proto.TypeCompte;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
class BankAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false, precision = 14, scale = 2)
    BigDecimal balance;
    @Column(nullable = false)
    LocalDate creation;
    @Column(nullable = false) @Enumerated(EnumType.STRING)
    TypeCompte type;

    protected BankAccount() {}

    BankAccount(BigDecimal balance, LocalDate creation, TypeCompte type) {
        this.balance = balance;
        this.creation = creation;
        this.type = type;
    }
}
