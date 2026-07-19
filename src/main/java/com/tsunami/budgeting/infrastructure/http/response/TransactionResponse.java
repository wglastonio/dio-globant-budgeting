package com.tsunami.budgeting.infrastructure.http.response;

import com.tsunami.budgeting.application.output.TransactionOutput;
import com.tsunami.budgeting.domain.Category;

public record TransactionResponse(String id, String description, Category category, double amount) {

    public static TransactionResponse fromDomain(TransactionOutput transactionOutput) {
        return new TransactionResponse(
            transactionOutput.id(),
            transactionOutput.description(),
            Category.valueOf(transactionOutput.category()),
            transactionOutput.amount()
        );
    }
    

}
