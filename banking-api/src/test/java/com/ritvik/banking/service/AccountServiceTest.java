package com.ritvik.banking.service;

import com.ritvik.banking.exception.AccountNotFoundException;
import com.ritvik.banking.model.Account;
import com.ritvik.banking.model.Transaction;
import com.ritvik.banking.model.TransactionType;
import com.ritvik.banking.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        // Fresh repository and service before each test
        accountService = new AccountService(new AccountRepository());
    }

    // ── ACCOUNT CREATION ──────────────────────────────────────────────────────

    @Test
    @DisplayName("Should create account with correct owner and balance")
    void createAccount_validInput_returnsAccount() {
        Account account = accountService.createAccount("Ritvik", 500.0);

        assertNotNull(account.getId());
        assertEquals("Ritvik", account.getOwnerName());
        assertEquals(500.0, account.getBalance());
    }

    @Test
    @DisplayName("Should throw when owner name is blank")
    void createAccount_blankName_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("  ", 100.0));
    }

    @Test
    @DisplayName("Should throw when initial balance is negative")
    void createAccount_negativeBalance_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ritvik", -50.0));
    }

    // ── GET ACCOUNT ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should retrieve account by ID")
    void getAccount_existingId_returnsAccount() {
        Account created = accountService.createAccount("Ritvik", 200.0);
        Account found = accountService.getAccount(created.getId());
        assertEquals(created.getId(), found.getId());
    }

    @Test
    @DisplayName("Should throw AccountNotFoundException for unknown ID")
    void getAccount_unknownId_throwsNotFoundException() {
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getAccount("nonexistent-id"));
    }

    // ── DEPOSIT ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should increase balance on deposit")
    void deposit_validAmount_increasesBalance() {
        Account account = accountService.createAccount("Ritvik", 100.0);
        accountService.deposit(account.getId(), 50.0);
        assertEquals(150.0, accountService.getAccount(account.getId()).getBalance());
    }

    @Test
    @DisplayName("Should throw on zero or negative deposit")
    void deposit_invalidAmount_throwsException() {
        Account account = accountService.createAccount("Ritvik", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(account.getId(), 0));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(account.getId(), -10));
    }

    // ── WITHDRAW ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should decrease balance on withdrawal")
    void withdraw_validAmount_decreasesBalance() {
        Account account = accountService.createAccount("Ritvik", 200.0);
        accountService.withdraw(account.getId(), 80.0);
        assertEquals(120.0, accountService.getAccount(account.getId()).getBalance());
    }

    @Test
    @DisplayName("Should throw on insufficient funds")
    void withdraw_insufficientFunds_throwsException() {
        Account account = accountService.createAccount("Ritvik", 50.0);
        assertThrows(IllegalStateException.class,
                () -> accountService.withdraw(account.getId(), 100.0));
    }

    @Test
    @DisplayName("Should throw on zero or negative withdrawal")
    void withdraw_invalidAmount_throwsException() {
        Account account = accountService.createAccount("Ritvik", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(account.getId(), -5));
    }

    // ── TRANSFER ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should transfer funds between accounts correctly")
    void transfer_validAccounts_updatesBalances() {
        Account sender = accountService.createAccount("Ritvik", 500.0);
        Account receiver = accountService.createAccount("Alice", 100.0);

        accountService.transfer(sender.getId(), receiver.getId(), 200.0);

        assertEquals(300.0, accountService.getAccount(sender.getId()).getBalance());
        assertEquals(300.0, accountService.getAccount(receiver.getId()).getBalance());
    }

    @Test
    @DisplayName("Should throw when transferring to same account")
    void transfer_sameAccount_throwsException() {
        Account account = accountService.createAccount("Ritvik", 500.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(account.getId(), account.getId(), 100.0));
    }

    @Test
    @DisplayName("Should throw when sender has insufficient funds for transfer")
    void transfer_insufficientFunds_throwsException() {
        Account sender = accountService.createAccount("Ritvik", 50.0);
        Account receiver = accountService.createAccount("Alice", 100.0);
        assertThrows(IllegalStateException.class,
                () -> accountService.transfer(sender.getId(), receiver.getId(), 200.0));
    }

    @Test
    @DisplayName("Should throw on negative transfer amount")
    void transfer_negativeAmount_throwsException() {
        Account sender = accountService.createAccount("Ritvik", 500.0);
        Account receiver = accountService.createAccount("Alice", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(sender.getId(), receiver.getId(), -50.0));
    }

    // ── TRANSACTION HISTORY ───────────────────────────────────────────────────

    @Test
    @DisplayName("Should record deposit in transaction history")
    void getTransactionHistory_afterDeposit_containsDepositRecord() {
        Account account = accountService.createAccount("Ritvik", 0.0);
        accountService.deposit(account.getId(), 300.0);

        List<Transaction> history = accountService.getTransactionHistory(account.getId());

        assertEquals(1, history.size());
        assertEquals(TransactionType.DEPOSIT, history.get(0).getType());
        assertEquals(300.0, history.get(0).getAmount());
    }

    @Test
    @DisplayName("Should record TRANSFER_OUT and TRANSFER_IN in respective histories")
    void getTransactionHistory_afterTransfer_recordsCorrectTypes() {
        Account sender = accountService.createAccount("Ritvik", 500.0);
        Account receiver = accountService.createAccount("Alice", 0.0);

        accountService.transfer(sender.getId(), receiver.getId(), 150.0);

        List<Transaction> senderHistory = accountService.getTransactionHistory(sender.getId());
        List<Transaction> receiverHistory = accountService.getTransactionHistory(receiver.getId());

        assertEquals(TransactionType.TRANSFER_OUT, senderHistory.get(0).getType());
        assertEquals(TransactionType.TRANSFER_IN, receiverHistory.get(0).getType());
    }
}
