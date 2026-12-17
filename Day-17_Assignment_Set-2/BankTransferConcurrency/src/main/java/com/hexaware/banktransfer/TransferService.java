package com.hexaware.banktransfer;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class TransferService {
    // Transaction is controlled by this Java method.
    public void transferUsingJdbc(int fromId, int toId, BigDecimal amount)
            throws BankTransferException {
        validate(fromId, toId, amount);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                BigDecimal fromBalance = getBalanceForUpdate(connection, fromId);
                getBalanceForUpdate(connection, toId);

                if (fromBalance.compareTo(amount) < 0) {
                    throw new BankTransferException("Insufficient balance");
                }

                updateBalance(connection, fromId, amount.negate());
                updateBalance(connection, toId, amount);

                connection.commit();
                System.out.println("JDBC transfer committed successfully.");
            } catch (Exception e) {
                try {
                    connection.rollback();
                    System.out.println("Transaction rolled back.");
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                if (e instanceof BankTransferException businessException) {
                    throw businessException;
                }
                if (e instanceof SQLException sqlException) {
                    throw new BankTransferException("Database transfer failed", sqlException);
                }
                throw new BankTransferException("Transfer failed", e);
            }
        } catch (SQLException e) {
            throw new BankTransferException("Could not connect to the database", e);
        }
    }

    // The stored procedure owns its transaction.
    public void transferUsingProcedure(int fromId, int toId, BigDecimal amount)
            throws BankTransferException {
        validate(fromId, toId, amount);

        try (Connection connection = DBConnection.getConnection();
             CallableStatement statement =
                     connection.prepareCall("{call transfer_funds(?, ?, ?)}")) {
            statement.setInt(1, fromId);
            statement.setInt(2, toId);
            statement.setBigDecimal(3, amount);
            statement.execute();
            System.out.println("Stored-procedure transfer completed successfully.");
        } catch (SQLException e) {
            // Convert low-level SQL details into an application/business exception.
            throw new BankTransferException("Bank transfer rejected: " + e.getMessage(), e);
        }
    }

    private BigDecimal getBalanceForUpdate(Connection connection, int accountId)
            throws SQLException, BankTransferException {
        String sql = "select balance from accounts where account_id = ? for update";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new BankTransferException("Account not found: " + accountId);
                }
                return result.getBigDecimal("balance");
            }
        }
    }

    private void updateBalance(Connection connection, int accountId, BigDecimal change)
            throws SQLException {
        String sql = "update accounts set balance = balance + ? where account_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, change);
            statement.setInt(2, accountId);
            statement.executeUpdate();
        }
    }

    private void validate(int fromId, int toId, BigDecimal amount)
            throws BankTransferException {
        if (fromId == toId) {
            throw new BankTransferException("Source and destination accounts must differ");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankTransferException("Amount must be greater than zero");
        }
    }
}
