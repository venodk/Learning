package repartners;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Design a Simple Banking System:
 ** Implement methods for createAccount, deposit, withdraw, and transfer.
 * <p>
 * Follow-up: Track and list the "top K" most active accounts by total transaction volume.
 */
public class BankService {
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();

    public void createAccount(String id, double initialDeposit) {
        accounts.putIfAbsent(id, new Account(id, initialDeposit));
    }

    public void deposit(String id, double amount) {
        Account acc = accounts.get(id);
        if (acc == null) return;
        acc.getLock().lock();
        try {
            acc.updateBalance(amount);
        } finally {
            acc.getLock().unlock();
        }
    }

    public boolean withdraw(String id, double amount) {
        Account acc = accounts.get(id);
        if (acc == null) return false;
        acc.getLock().lock();
        try {
            if (acc.getBalance() < amount) return false;
            acc.updateBalance(-amount);
            return true;
        } finally {
            acc.getLock().unlock();
        }
    }

    /**
     * SE3 Tip: To avoid Deadlocks in transfers, always lock accounts
     * in a consistent order (e.g., by ID string comparison).
     */
    public boolean transfer(String fromId, String toId, double amount) {
        if (fromId.equals(toId)) return false;

        Account from = accounts.get(fromId);
        Account to = accounts.get(toId);
        if (from == null || to == null) return false;

        // Deadlock Prevention: Sort locks by ID
        Account first = fromId.compareTo(toId) < 0 ? from : to;
        Account second = fromId.compareTo(toId) < 0 ? to : from;

        first.getLock().lock();
        second.getLock().lock();
        try {
            if (from.getBalance() < amount) return false;
            from.updateBalance(-amount);
            to.updateBalance(amount);
            return true;
        } finally {
            second.getLock().unlock();
            first.getLock().unlock();
        }
    }

    // Follow-up: Top K most active accounts
    public List<String> getTopKActiveAccounts(int k) {
        return accounts.values().stream()
                .sorted(Comparator.comparingDouble(Account::getTotalVolume).reversed())
                .limit(k)
                .map(Account::getAccountId)
                .toList();
    }
}
