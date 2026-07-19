package com.tsunami.budgeting.infrastructure.http.request;

import com.tsunami.budgeting.application.input.PersistTransactionInput;
import com.tsunami.budgeting.domain.Category;

public record TransactionRequest(String description, Category category, double amount) {

    public PersistTransactionInput toInput() {
        return new PersistTransactionInput(description, category, amount);
    }

}
