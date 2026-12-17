package pet.proect.finflow.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import pet.proect.finflow.dto.TransferRequest;
import pet.proect.finflow.dto.TransactionResponse;
import pet.proect.finflow.entity.Transaction;
import pet.proect.finflow.service.TransferService;

import java.util.UUID;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> transfer(
            @RequestBody TransferRequest request,
            @AuthenticationPrincipal UUID userId
    ) {

        Transaction transaction = transferService.transfer(request, userId);

        TransactionResponse response = TransactionResponse.from(transaction);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}