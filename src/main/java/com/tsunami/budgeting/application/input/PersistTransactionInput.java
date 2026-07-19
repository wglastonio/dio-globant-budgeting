package com.tsunami.budgeting.application.input;

import com.tsunami.budgeting.domain.Category;

import org.springframework.ai.tool.annotation.ToolParam;

public record PersistTransactionInput(
    @ToolParam(description = "The transaction description.") String description,
    @ToolParam(description = "The transaction category.") Category category,
    @ToolParam(description = "The transaction amount.") double amount) {

    public PersistTransactionInput(String description, Category category, double amount) {
        this.description = description;
        this.category = category;
        this.amount = amount;
    }

}
