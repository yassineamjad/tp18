package edu.mlia.bankrpc;
import org.springframework.data.jpa.repository.JpaRepository;

interface BankRepository extends JpaRepository<BankAccount,Long> {}
