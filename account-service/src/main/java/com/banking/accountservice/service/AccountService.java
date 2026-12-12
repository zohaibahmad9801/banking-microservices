package com.banking.accountservice.service;


import com.banking.accountservice.dto.AccountResponse;
import com.banking.accountservice.dto.CreateAccountRequest;
import com.banking.accountservice.entity.Account;
import com.banking.accountservice.entity.AccountStatus;
import com.banking.accountservice.entity.AccountType;
import com.banking.accountservice.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;


@Service
@Slf4j
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private static final SecureRandom secureRandom = new SecureRandom();

    public AccountResponse createAccount(CreateAccountRequest request){

        log.info("Creating account for:{}", request.getEmail());

        if(accountRepository.existsByEmail(request.getEmail())){
             throw new RuntimeException("Account already exist for email:" + request.getEmail());
        }

        Account account = new Account();
        account.setAccountHolderName(request.getAccountHolderName());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());
        account.setAccountType(request.getAccountType());
        account.setStatus(AccountStatus.ACTIVE);
        account.setBalance(request.getIntialDeposit());
        account.setAccountNumber(generateAccounNumber());
        account.setDailyTransactionLimit(
                request.getAccountType() == AccountType.SAVINGS? new BigDecimal("100000")
                        :new BigDecimal("500000")
        );

        Account savedAccount = accountRepository.save(account);
        log.info("Account Created {}", savedAccount.getAccountNumber());

        return mapToResponse(savedAccount);

    }

    /*
    * This method returns account response after finding a match using account parameter
    * from DB.
    * @param accountNumber
    * */
    public AccountResponse getAccount(String accountNumber){

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new RuntimeException("Account Not Found"));

        return mapToResponse(account);

    }

    /*
     * This method returns balance as response for a specific account number
     * after finding a match using account parameter
     * from DB.
     * @param accountNumber
     * */
    public BigDecimal getBalance(String accountNumber){

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new RuntimeException("Account Not Found"));

        return account.getBalance();
    }

    /*
    *
    * Block account - called by Fraud Detection Service via Kafka
    * @param accountNumber
    *
    * */
    public void blockAccount(String accountNumber){

        log.info("Blocking account{}", accountNumber);
        Account  account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new RuntimeException("Account not found"));

        account.setStatus(AccountStatus.BLOCKED);
        accountRepository.save(account);
        log.info("Account blocked: {}", accountNumber);

    }

    /*
    * Deduct balance from sender account
    * Called by transaction Service
    * @param accountNumber
    * @param amount
    * */

    public void deductBalance(String accountNumber, BigDecimal amount){

        log.info("Deducting balance {} from account: {}", amount, accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new RuntimeException("Account not found"));

        if(account.getStatus() != AccountStatus.ACTIVE){
            throw new RuntimeException("Account is not active: "+accountNumber);
        }

        if(account.getBalance().compareTo(amount)< 0){
            throw  new RuntimeException("Insufficient funds for account: "+accountNumber);
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        log.info("Balance updated. New Balance: {}", account.getBalance());


    }

    /*
    * Credit Balance
    * Called by Transaction service via kafka
    * @param accountNumber
    * @param amount
    * */
    public void creditBalance(String accountNumber, BigDecimal amount){

        log.info("Crediting {} to account : {}", amount, accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        log.info("Balance credited. New Balance: {}", account.getBalance());


    }


    /* This methods generates unique 12-digit account number  */
    private String generateAccounNumber(){

      String accountNumber;

      do{
         long number = secureRandom.nextLong(1_000_000_000_000L);

         accountNumber = String.format("%012d", number);
      }while(accountRepository.existsByAccountNumber(accountNumber));

      return accountNumber;
    }

    private AccountResponse mapToResponse(Account account){
        AccountResponse response = new AccountResponse();
        response.setId(account.getId());
        response.setAccountHolderName(account.getAccountHolderName());
        response.setAccountType(account.getAccountType());
        response.setBalance(account.getBalance());
        response.setEmail(account.getEmail());
        response.setPhone(account.getPhone());
        response.setStatus(account.getStatus());
        response.setAccountNumber(account.getAccountNumber());
        response.setDailyTransactionLimit(account.getDailyTransactionLimit());
        response.setCreatedAt(account.getCreatedAt());

        return response;

    }

}
