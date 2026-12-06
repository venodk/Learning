package repartners;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.locks.ReentrantLock;

class Account {
    private final String accountId;
    private double balance;
    private final ReentrantLock lock = new ReentrantLock();
    // DoubleAdder is highly efficient for frequent updates to transaction volume
    private final DoubleAdder totalVolume = new DoubleAdder();

    public Account(String accountId, double initialBalance) {
        this.accountId = accountId;
        this.balance = initialBalance;
    }

    public String getAccountId() { return accountId; }
    public double getBalance() { return balance; }
    public double getTotalVolume() { return totalVolume.sum(); }
    public ReentrantLock getLock() { return lock; }

    public void updateBalance(double amount) {
        this.balance += amount;
        this.totalVolume.add(Math.abs(amount)); // Volume is the sum of all movement
    }
}
