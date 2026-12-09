package pet.proect.finflow.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pet.proect.finflow.dto.AccountResponse;
import pet.proect.finflow.dto.CreateAccountRequest;
import pet.proect.finflow.entity.Account;
import pet.proect.finflow.service.AccountService;

import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class AccountController{
    private final AccountService accountService;

    public AccountController(AccountService accountService){
        this.accountService=accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> openAccount(@RequestBody CreateAccountRequest request, @AuthenticationPrincipal UUID userId){
        Account account = accountService.openAccount(userId,  request.currency());

        AccountResponse response = new AccountResponse(
                account.getId(),
                account.getCurrency(),
                account.getBalance()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }



}
