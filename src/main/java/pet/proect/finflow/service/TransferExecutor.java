package pet.proect.finflow.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pet.proect.finflow.entity.Account;
import pet.proect.finflow.entity.OutboxEvent;
import pet.proect.finflow.entity.Transaction;
import pet.proect.finflow.dto.TransferRequest;
import pet.proect.finflow.repository.AccountRepository;
import pet.proect.finflow.repository.OutboxEventRepository;
import pet.proect.finflow.repository.TransactionRepository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransferExecutor {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public TransferExecutor(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            OutboxEventRepository outboxEventRepository,
            ObjectMapper objectMapper
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Transaction execute(TransferRequest request, UUID userId) {

        // 1. Проверяем, что счета разные
        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot transfer to the same account"
            );
        }

        // 2. Проверяем сумму
        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transfer amount must be greater than zero"
            );
        }

        // 3. Находим счёт отправителя
        Account fromAccount = accountRepository
                .findById(request.fromAccountId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sender account not found"
                ));

        // 4. Проверяем владельца счёта
        if (!fromAccount.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not own this account"
            );
        }

        // 5. Проверяем идемпотентность
        Optional<Transaction> existing =
                transactionRepository.findByIdempotencyKey(
                        request.idempotencyKey()
                );

        if (existing.isPresent()) {
            return existing.get();
        }

        // 6. Находим счёт получателя
        Account toAccount = accountRepository
                .findById(request.toAccountId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Receiver account not found"
                ));

        // 7. Проверяем валюты
        if (!fromAccount.getCurrency().equals(toAccount.getCurrency())) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Account currencies do not match"
            );
        }

        // 8. Проверяем баланс
        if (fromAccount.getBalance().compareTo(request.amount()) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Insufficient funds"
            );
        }

        // 9. Списываем деньги
        fromAccount.setBalance(
                fromAccount.getBalance().subtract(request.amount())
        );

        // 10. Зачисляем деньги
        toAccount.setBalance(
                toAccount.getBalance().add(request.amount())
        );

        // 11. Сохраняем счета
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        // 12. Создаём транзакцию
        Transaction transaction = new Transaction();

        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(request.amount());
        transaction.setCurrency(fromAccount.getCurrency());
        transaction.setStatus("SUCCESS");
        transaction.setIdempotencyKey(request.idempotencyKey());
// 13. Сохраняем транзакцию
        transaction = transactionRepository.save(transaction);
// 14. Создаём данные для события
        Map<String, Object> payload= new HashMap<>();

        payload.put("transactionId", transaction.getId());
        payload.put("fromAccountId", fromAccount.getId());
        payload.put("toAccountId", toAccount.getId());
        payload.put("amount", transaction.getAmount());
        payload.put("currency", transaction.getCurrency());
// 15. Превращаем Map в JSON
        String jsonPayload;
        try{
            jsonPayload = objectMapper.writeValueAsString(payload);
        } catch (JacksonException e){
            throw new IllegalStateException("Failed to serialize transfer event", e);
        }
// 16. Создаём OutboxEvent
        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setEventType("transfer.completed");
        outboxEvent.setPayload(jsonPayload);
// 17. Сохраняем событие
        outboxEventRepository.save(outboxEvent);

        return transaction;
    }
}