package pet.proect.finflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pet.proect.finflow.entity.OutboxEvent;

import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {
    List<OutboxEvent> findByProcessedAtIsNull();
}
