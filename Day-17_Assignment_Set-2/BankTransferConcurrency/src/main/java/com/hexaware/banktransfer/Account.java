package com.hexaware.banktransfer;

import java.math.BigDecimal;

public record Account(int accountId, String accountHolder, BigDecimal balance) {
}
