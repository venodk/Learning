package wise;

import java.io.*;
import java.util.*;
import java.text.*;
import java.math.*;
import java.util.regex.*;
import java.sql.Timestamp;

class OrderExecutionService {

    /**
     * Business customers can set up multiple orders - transfers to be executed at a future date. These orders are funded from the balance. We want to add
     * a feature to fund them from a different balance
     */

    OrderRepository orderRepository;
    AccountRepository accountRepository;

    // called every day and it tries to execute Orders
    public void executeOrders(Long customerId) {
        var orders = orderRepository.getOrders(customerId);
        var accounts = accountRepository.getAccounts(customerId);
        var pendingOrders = orders.stream().filter(order -> order.state == State.PENDING).toList();

        for (var order : pendingOrders) {
            var orderAmount = order.amount;
            var accountsWithBalance = accounts.stream().filter(account -> account.balance.compareTo(BigDecimal.ZERO) > 0).toList();
            var accountsBalance = accountsWithBalance.stream().map(account -> account.balance).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (accountsBalance.compareTo(orderAmount) < 0) {
                order.state = State.FAILED;
                orderRepository.save(order);
                continue;
            }

            for (var account : accountsWithBalance) {
                if (account.balance.compareTo(orderAmount) >= 0) {
                    account.balance = account.balance.subtract(order.amount);
                    order.execute();
                    order.state = State.EXECUTED;
                    orderRepository.save(order);
                } else {
                    orderAmount = orderAmount.subtract(account.balance);
                    account.balance = BigDecimal.ZERO;
                }
                accountRepository.save(account);
            }
        }
    }
}

interface OrderRepository {
    List<Order> getOrders(Long customerId);
    void save(Order Order);
}

interface AccountRepository {
    Account getAccount(Long accountId);
    List<Account> getAccounts(Long customerId);
    void save(Account account);
}

class Account {
    Long accountId;
    Long customerId;
    Currency currency;
    BigDecimal balance;
}

class Order {
    Long OrderId;
    Currency currency;
    BigDecimal amount;
    Long externalAccountId;
    Timestamp executionDate;
    // PENDING, EXECUTED, FAILED
    State state;

    public void execute() {
        // Executes the order. No need to implement.
        // This can sometimes throw a runtime exception.
    }
}

enum State {
    PENDING, EXECUTED, FAILED
}

enum Currency {
    GBP, EUR, USD, BRL, AUD, NZD // ... and many more
}