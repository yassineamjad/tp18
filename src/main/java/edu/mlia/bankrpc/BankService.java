package edu.mlia.bankrpc;

import edu.mlia.bankrpc.proto.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class BankService {
    private final BankRepository repository;

    BankService(BankRepository repository) {
        this.repository = repository;
    }

    List<Compte> all() {
        return repository.findAll(Sort.by("id")).stream().map(BankService::map).toList();
    }

    Optional<Compte> find(long id) {
        return repository.findById(id).map(BankService::map);
    }

    @Transactional
    Compte save(CompteRequest input) {
        float amount = input.getSolde();
        if (!Float.isFinite(amount) || amount < 0 || amount >= 1_000_000_000_000F
                || input.getType() == TypeCompte.UNRECOGNIZED) {
            throw new IllegalArgumentException("Solde ou type de compte invalide.");
        }
        BigDecimal balance = new BigDecimal(Float.toString(amount)).setScale(2, RoundingMode.HALF_UP);
        return map(repository.save(new BankAccount(balance, LocalDate.parse(input.getDateCreation()), input.getType())));
    }

    SoldeStats total() {
        List<BankAccount> accounts = repository.findAll();
        BigDecimal sum = accounts.stream().map(account -> account.balance).reduce(BigDecimal.ZERO, BigDecimal::add);
        return SoldeStats.newBuilder().setCount(accounts.size()).setSum(sum.floatValue())
                .setAverage(accounts.isEmpty() ? 0 : sum.divide(BigDecimal.valueOf(accounts.size()), 2, RoundingMode.HALF_UP).floatValue())
                .build();
    }

    private static Compte map(BankAccount account) {
        return Compte.newBuilder().setId(account.id.toString()).setSolde(account.balance.floatValue())
                .setDateCreation(account.creation.toString()).setType(account.type).build();
    }
}
