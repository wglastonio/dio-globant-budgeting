package com.tsunami.budgeting.application;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import com.tsunami.budgeting.application.input.PersistTransactionInput;
import com.tsunami.budgeting.application.output.TransactionOutput;
import com.tsunami.budgeting.domain.Transaction;
import com.tsunami.budgeting.domain.TransactionRepository;

@Service
public class PersistTransactionUseCase {
    private final TransactionRepository transactionRepository;

    public PersistTransactionUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "PersistTransactionUseCase", description = "Use case for persisting a transaction in the system.")
    public TransactionOutput execute(@ToolParam(description = "The transaction input data.") PersistTransactionInput input) {
        var transactionRepositorySave = transactionRepository.save(
            new Transaction(input.description(), input.category(), input.amount()));
            
        return TransactionOutput.fromDomain(transactionRepositorySave);
    }
}
