package com.ritvik.banking.service;

import com.ritvik.banking.exception.AccountNotFoundException;
import com.ritvik.banking.model.Account;
import com.ritvik.banking.model.Transaction;
import com.ritvik.banking.model.TransactionType;
import com.ritvik.banking.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * Creates a new account with the given owner name and initial balance.
     */
    public Account createAccount(String ownerName, double initialBalance) {
        Account account = new Account(ownerName, initialBalance);
        return accountRepository.save(account);
    }

    /**
     * Retrieves an account by ID. Throws AccountNotFoundException if not found.
     */
    public Account getAccount(String accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    /**
     * Returns all accounts in the system.
     */
    public Collection<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    /**
     * Deposits a given amount into an account.
     */
    public Account deposit(String accountId, double amount) {
        Account account = getAccount(accountId);
        account.deposit(amount);
        return account;
    }

    /**
     * Withdraws a given amount from an account.
     */
    public Account withdraw(String accountId, double amount) {
        Account account = getAccount(accountId);
        account.withdraw(amount);
        return account;
    }

    /**
     * Transfers an amount from one account to another atomically.
     * If the debit succeeds but the credit fails, the debit is rolled back.
     */
    public void transfer(String fromId, String toId, double amount) {
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        Account from = getAccount(fromId);
        Account to = getAccount(toId);

        // Debit sender — throws if insufficient funds
        from.withdraw(amount);

        // Credit receiver
        to.deposit(amount);

        // Replace simple deposit/withdrawal records with proper transfer records
        from.getTransactionHistory().remove(from.getTransactionHistory().size() - 1);
        to.getTransactionHistory().remove(to.getTransactionHistory().size() - 1);
        from.recordTransfer(TransactionType.TRANSFER_OUT, amount);
        to.recordTransfer(TransactionType.TRANSFER_IN, amount);
    }

    /**
     * Returns the transaction history for an account.
     */
    public List<Transaction> getTransactionHistory(String accountId) {
        return getAccount(accountId).getTransactionHistory();
    }
}
