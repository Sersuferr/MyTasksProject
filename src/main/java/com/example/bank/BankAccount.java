package com.example.bank;


import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class BankAccount {
    private final String accountNumber;
    private double balance;
    private final Lock lock = new ReentrantLock();
    private static final AtomicLong accountCounter = new AtomicLong(0);

    public BankAccount(double initialBalance) {
        this.accountNumber = "ACCOUNT-" + accountCounter.incrementAndGet();
        this.balance = initialBalance;
    }
    /**
     * Публичные методы с блокировкой*/
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Sum amount must be positive");
        }

        lock.lock();
        try {
            balance += amount;
        } finally {
            lock.unlock();
        }
    }


    public boolean withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Sum amount must be positive");
        }

        lock.lock();
        try {
            if (balance >= amount) {
                balance -= amount;
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    public double getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Lock getLock() {
        return lock;
    }
    /**
     * default методы для использования в ConcurentBank, блокировки осуществляются там*/
    boolean tryWithdrawLocked(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    void depositLocked(double amount) {
        balance += amount;
    }
//    @Override
//    public boolean equals(Object o) {
//        if (o == null || getClass() != o.getClass()) return false;
//        BankAccount that = (BankAccount) o;
//        return Objects.equals(accountNumber, that.accountNumber);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hashCode(accountNumber);
//    }
}

