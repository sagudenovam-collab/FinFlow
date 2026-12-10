package pet.proect.finflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pet.proect.finflow.entity.Transaction;

import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
}
