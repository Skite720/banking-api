package com.ritvik.banking.controller;

import com.ritvik.banking.model.Account;
import com.ritvik.banking.model.Transaction;
import com.ritvik.banking.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // ── CREATE ACCOUNT ────────────────────────────────────────────────────────
    // POST /api/accounts
    // Body: { "ownerName": "John Doe", "initialBalance": 500.00 }
    @PostMapping
    public ResponseEntity<Account> createAccount(@RequestBody Map<String, Object> body) {
        String ownerName = (String) body.get("ownerName");
        double initialBalance = ((Number) body.get("initialBalance")).doubleValue();
        Account account = accountService.createAccount(ownerName, initialBalance);
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    // ── GET ALL ACCOUNTS ──────────────────────────────────────────────────────
    // GET /api/accounts
    @GetMapping
    public ResponseEntity<Collection<Account>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    // ── GET SINGLE ACCOUNT ────────────────────────────────────────────────────
    // GET /api/accounts/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccount(@PathVariable String id) {
        return ResponseEntity.ok(accountService.getAccount(id));
    }

    // ── DEPOSIT ───────────────────────────────────────────────────────────────
    // POST /api/accounts/{id}/deposit
    // Body: { "amount": 200.00 }
    @PostMapping("/{id}/deposit")
    public ResponseEntity<Account> deposit(@PathVariable String id,
                                           @RequestBody Map<String, Number> body) {
        double amount = body.get("amount").doubleValue();
        return ResponseEntity.ok(accountService.deposit(id, amount));
    }

    // ── WITHDRAW ──────────────────────────────────────────────────────────────
    // POST /api/accounts/{id}/withdraw
    // Body: { "amount": 100.00 }
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Account> withdraw(@PathVariable String id,
                                            @RequestBody Map<String, Number> body) {
        double amount = body.get("amount").doubleValue();
        return ResponseEntity.ok(accountService.withdraw(id, amount));
    }

    // ── TRANSFER ──────────────────────────────────────────────────────────────
    // POST /api/accounts/transfer
    // Body: { "fromId": "...", "toId": "...", "amount": 150.00 }
    @PostMapping("/transfer")
    public ResponseEntity<Map<String, String>> transfer(@RequestBody Map<String, Object> body) {
        String fromId = (String) body.get("fromId");
        String toId = (String) body.get("toId");
        double amount = ((Number) body.get("amount")).doubleValue();
        accountService.transfer(fromId, toId, amount);
        return ResponseEntity.ok(Map.of("message", "Transfer successful"));
    }

    // ── TRANSACTION HISTORY ───────────────────────────────────────────────────
    // GET /api/accounts/{id}/transactions
    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable String id) {
        return ResponseEntity.ok(accountService.getTransactionHistory(id));
    }
}
