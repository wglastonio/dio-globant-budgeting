package com.tsunami.budgeting.application.output;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.tsunami.budgeting.domain.Transaction;

public record TransactionOutput(String id, String description, String category, double amount) {

    public static TransactionOutput fromDomain(Transaction transaction) {
        return new TransactionOutput(
            transaction.getId().uuid().toString(), 
            transaction.getDescription(), 
            transaction.getCategory().toString(),
            BigDecimal.valueOf(transaction.getAmount()).setScale(2, RoundingMode.HALF_UP).doubleValue());
    }

}
