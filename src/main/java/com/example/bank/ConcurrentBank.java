package com.example.bank;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;


class ConcurrentBank {
    private final ConcurrentMap<String, BankAccount> accounts = new ConcurrentHashMap<>();

    public BankAccount createAccount(double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("The opening balance cannot be negative.");
        }

        BankAccount account = new BankAccount(initialBalance);
        accounts.put(account.getAccountNumber(), account);
        return account;
    }

    public boolean transfer(BankAccount fromAccount, BankAccount toAccount, double amount) {
        if (fromAccount == null || toAccount == null) {
            throw new IllegalArgumentException("Accounts cannot be null");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("The transfer amount must be positive");
        }
        if (fromAccount.equals(toAccount)) {
            throw new IllegalArgumentException("You cannot transfer funds to the same account.");
        }

        BankAccount firstLock = fromAccount;
        BankAccount secondLock = toAccount;

        if (fromAccount.getAccountNumber().compareTo(toAccount.getAccountNumber()) > 0) {
            firstLock = toAccount;
            secondLock = fromAccount;
        }

        firstLock.getLock().lock();
        secondLock.getLock().lock();
            try {
                if (fromAccount.tryWithdrawLocked(amount)) {
                    toAccount.depositLocked(amount);
                    return true;
                }
                return false;

        } finally {
            secondLock.getLock().unlock();
            firstLock.getLock().unlock();
        }
    }


    public double getTotalBalance() {
        List<BankAccount> snapshot = new ArrayList<>(accounts.values());

        double total = 0;
        for (BankAccount account : snapshot) {
            total += account.getBalance();
        }
        return total;
    }
}
