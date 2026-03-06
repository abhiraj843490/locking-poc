package com.locking.system.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

@Entity
public class Account {
    @Id
    private Long id;
    private int balance;
    @Version
    private int version;


    public Account() {}
    public Account(Long id, int balance) {
        this.id = id;
        this.balance = balance;
    }

    public Long getId() { return id; }
    public int getBalance() { return balance; }

    public void setBalance(int balance) {
        this.balance = balance;
    }
}
