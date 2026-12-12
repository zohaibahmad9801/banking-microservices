    package com.banking.accountservice.controler;


import com.banking.accountservice.dto.AccountResponse;
import com.banking.accountservice.dto.CreateAccountRequest;
import com.banking.accountservice.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(

            @Valid @RequestBody CreateAccountRequest request
            ){

        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(request));

    }

    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable String accountNumber){

        return ResponseEntity.ok(accountService.getBalance(accountNumber));

    }

    @PutMapping("/{accountNumber}/block")
    public  ResponseEntity<String> blockAccount(
            @PathVariable String accountNumber){
        accountService.blockAccount(accountNumber);
        return ResponseEntity.ok("Account blocked Sucessfully");
    }

    /*
    * SAGA STEP 1: Deduct Balance
    *
    *Called by Transaction Service When transfer is intiated
    *
    * */

    @PutMapping("/{accountNumber}/deduct")
    public ResponseEntity<String> deductBalance(
            @PathVariable String accountNumber,
            @RequestParam BigDecimal amount){

        accountService.deductBalance(accountNumber, amount);

        return ResponseEntity.ok("Balance deducted Sucessfully");

    }

    /*
    * SAGA STEP 4 - Compensating transaction endpoint
    * CALLED BY TRANSACTION SERVICE IN TWO SCENARIO:
    * 1. Fraud detected -> refund sender(undo step 1)
    * 2. Transaction Completed -> Credit Receiver
    *
    * */


    @PutMapping("/{accountNumber}/credit")
    public ResponseEntity<String>  creditBalance(@PathVariable String accountNumber,
                                                 @RequestParam BigDecimal amount){
        accountService.creditBalance(accountNumber,amount);
        return ResponseEntity.ok("Balance credited sucessfully");
    }

}
