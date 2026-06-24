package com.ritvik.banking.repository;

import com.ritvik.banking.model.Account;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class AccountRepository {

    private final Map<String, Account> store = new HashMap<>();

    public Account save(Account account) {
        store.put(account.getId(), account);
        return account;
    }

    public Optional<Account> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public Collection<Account> findAll() {
        return store.values();
    }

    public boolean existsById(String id) {
        return store.containsKey(id);
    }
}
