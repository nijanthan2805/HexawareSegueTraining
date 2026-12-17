package com.hexaware.banktransfer;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        try {
            new ConcurrencyDemo().run();
            new ThreadComparison().run();

            TransferService transferService = new TransferService();

            // Test the JDBC transaction. Change IDs/amount as needed.
            transferService.transferUsingJdbc(101, 102, new BigDecimal("500.00"));

            // Test the stored procedure separately when required.
            // transferService.transferUsingProcedure(101, 102, new BigDecimal("250.00"));

            AccountCache accountCache = new AccountCache();
            Account account = accountCache.findAccount(101);
            System.out.println("\nCached account lookup: " + account);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Program interrupted.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
