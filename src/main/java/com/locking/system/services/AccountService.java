package com.locking.system.services;

import com.locking.system.Entity.Account;
import com.locking.system.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final AccountRepository repo;
    public AccountService(AccountRepository repo) {
        this.repo = repo;
    }

    // ❌ WITHOUT LOCKING
    @Transactional
    public void withdrawWithoutLock(Long id, int amount) {

        Account acc = repo.findById(id).orElseThrow();
        simulateDelay();

        acc.setBalance(acc.getBalance() - amount);
        System.out.println(Thread.currentThread().getName() + " -> Balance: " + acc.getBalance());
    }

    // ✅ OPTIMISTIC LOCKING
    @Transactional
    public void withdrawOptimistic(Long id, int amount) {
        Account acc = repo.findById(id).orElseThrow();
        simulateDelay();
        acc.setBalance(acc.getBalance() - amount);
        System.out.println(Thread.currentThread().getName() + " -> Balance: " + acc.getBalance());
    }

    // ✅ PESSIMISTIC LOCKING
    @Transactional
    public void withdrawPessimistic(Long id, int amount) {
        Account acc = repo.findByIdForUpdate(id);

        simulateDelay();// 2 sec delay
        acc.setBalance(acc.getBalance() - amount);
        System.out.println(Thread.currentThread().getName() + " -> Balance: " + acc.getBalance());
    }

    private void simulateDelay() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
