package com.tsunami.budgeting.infrastructure.persistence.entity;

import java.util.UUID;

import com.tsunami.budgeting.domain.Category;
import com.tsunami.budgeting.domain.Transaction;
import com.tsunami.budgeting.domain.TransactionId;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionEntity {
    @Id
    private UUID id;
    private String description;

    @Enumerated(EnumType.STRING)
    private Category category;
    
    private double amount;

    public static TransactionEntity fromDomain(Transaction transaction) {
        return new TransactionEntity(
            transaction.getId().uuid(),
            transaction.getDescription(),
            transaction.getCategory(),
            transaction.getAmount()
        );
    }

    public Transaction toDomain() {
        return new Transaction(
            new TransactionId(this.id),
            this.description,
            this.category,
            this.amount
        );
    }
}
