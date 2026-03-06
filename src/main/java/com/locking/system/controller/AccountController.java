package com.locking.system.controller;

import com.locking.system.Entity.Account;
import com.locking.system.repository.AccountRepository;
import com.locking.system.services.AccountService;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/test")
public class AccountController {

    private final AccountService service;
    private final AccountRepository repo;

    public AccountController(AccountService service, AccountRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    // Initialize DB
    @GetMapping("/init")
    public String init() {
        repo.save(new Account(1L, 100));
        return "Account created with balance 100";
    }

    // ❌ Without Locking
    @GetMapping("/without-lock")
    public String testWithoutLock() throws Exception {
        ExecutorService ex = Executors.newFixedThreadPool(2);

        ex.submit(() -> service.withdrawWithoutLock(1L, 80));
        ex.submit(() -> service.withdrawWithoutLock(1L, 80));

        ex.shutdown();

        return "Executed without locking";
    }

    // ✅ Optimistic Locking
    @GetMapping("/optimistic")
    public String testOptimistic() throws Exception {
        ExecutorService ex = Executors.newFixedThreadPool(2);

        ex.submit(() -> {
            try {
                service.withdrawOptimistic(1L, 80);
                System.out.println("THREAD 1: ");
            } catch (Exception e) {
                System.out.println("Optimistic Lock Exception: " + e.getMessage());
            }
        });

        ex.submit(() -> {
            try {
                service.withdrawOptimistic(1L, 80);
                System.out.println("THREAD 2: ");
            } catch (Exception e) {
                System.out.println("Optimistic Lock Exception: " + e.getMessage());
            }
        });

        ex.shutdown();

        return "Executed optimistic locking";
    }

    // ✅ Pessimistic Locking
    @GetMapping("/pessimistic")
    public String testPessimistic() throws Exception {
        ExecutorService ex = Executors.newFixedThreadPool(2);

        ex.submit(() -> service.withdrawPessimistic(1L, 80));
        ex.submit(() -> service.withdrawPessimistic(1L, 80));

        ex.shutdown();

        return "Executed pessimistic locking";
    }
}
