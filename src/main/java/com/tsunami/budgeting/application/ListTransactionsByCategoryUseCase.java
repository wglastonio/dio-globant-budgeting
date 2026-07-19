package com.tsunami.budgeting.application;

import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import com.tsunami.budgeting.application.output.TransactionOutput;
import com.tsunami.budgeting.domain.Category;
import com.tsunami.budgeting.domain.TransactionRepository;

@Service
public class ListTransactionsByCategoryUseCase {
    private final TransactionRepository transactionRepository;

    public ListTransactionsByCategoryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "ListTransactionsByCategoryUseCase", description = "Use case for listing transactions by category.")
    public List<TransactionOutput> execute(@ToolParam(description = "The category to filter transactions by.") Category category) {
        var transactions = transactionRepository.findAllByCategory(category);
        return transactions.stream()
                .map(TransactionOutput::fromDomain)
                .toList();
    }
}
