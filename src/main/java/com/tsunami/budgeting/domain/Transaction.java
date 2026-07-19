package com.tsunami.budgeting.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Transaction {

    private TransactionId id;
    private String description;
    private Category category;
    private double amount;

    public Transaction(String description, Category category, double amount) {
        this.id = new TransactionId();
        this.description = description;
        this.category = category;
        this.amount = amount;
    }
}
