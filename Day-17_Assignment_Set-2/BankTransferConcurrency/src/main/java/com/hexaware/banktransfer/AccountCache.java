package com.hexaware.banktransfer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.ConcurrentHashMap;

public class AccountCache {
    private final ConcurrentHashMap<Integer, Account> cache = new ConcurrentHashMap<>();

    public Account findAccount(int accountId) throws SQLException {
        Account cached = cache.get(accountId);
        if (cached != null) {
            return cached;
        }

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "select account_id, account_holder, balance from accounts where account_id = ?")) {
            statement.setInt(1, accountId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    Account account = new Account(
                            result.getInt("account_id"),
                            result.getString("account_holder"),
                            result.getBigDecimal("balance"));
                    // putIfAbsent keeps one safely published value if calls happen together.
                    Account existing = cache.putIfAbsent(accountId, account);
                    return existing == null ? account : existing;
                }
            }
        }
        return null;
    }

    public void updateCachedBalance(int accountId, java.math.BigDecimal balance) {
        cache.computeIfPresent(accountId, (id, oldAccount) ->
                new Account(id, oldAccount.accountHolder(), balance));
    }

    public void clear() {
        cache.clear();
    }
}
