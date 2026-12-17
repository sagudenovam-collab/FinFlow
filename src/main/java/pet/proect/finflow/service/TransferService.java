package pet.proect.finflow.service;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pet.proect.finflow.entity.Transaction;
import pet.proect.finflow.dto.TransferRequest;

import java.util.UUID;

@Service
public class TransferService {

    private final TransferExecutor transferExecutor;

    public TransferService(TransferExecutor transferExecutor) {
        this.transferExecutor = transferExecutor;
    }

    // Внешний метод: повторные попытки
    public Transaction transfer(TransferRequest request, UUID userId) {

        int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            try {
                return transferExecutor.execute(request, userId);

            } catch (ObjectOptimisticLockingFailureException e) {

                if (attempt == maxAttempts) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Не удалось выполнить перевод из-за конкурентного изменения счёта, попробуйте снова"
                    );
                }
            }
        }

        throw new IllegalStateException("unreachable");
    }
}