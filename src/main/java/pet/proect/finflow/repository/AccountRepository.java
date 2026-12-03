package pet.proect.finflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pet.proect.finflow.entity.Account;

import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {
}
