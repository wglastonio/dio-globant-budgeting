package com.tsunami.budgeting.infrastructure.persistence.repository;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Repository;

import com.tsunami.budgeting.domain.Category;
import com.tsunami.budgeting.domain.Transaction;
import com.tsunami.budgeting.domain.TransactionId;
import com.tsunami.budgeting.domain.TransactionRepository;
import com.tsunami.budgeting.infrastructure.persistence.entity.TransactionEntity;

@Repository
public class JpaTransactionRepository implements TransactionRepository {

    private final TransactionEntityRepository transactionEntityRepository;

    public JpaTransactionRepository(TransactionEntityRepository transactionEntityRepository) {
        this.transactionEntityRepository = transactionEntityRepository;
    }

    @Override
    public Transaction save(Transaction transaction) {
        var transactionEntity = TransactionEntity.fromDomain(transaction);
        var savedEntity = transactionEntityRepository.save(transactionEntity);
        return savedEntity.toDomain();
    }

    @Override
    public List<Transaction> findAll() {
        var entities = transactionEntityRepository.findAll();
        return entities.stream()
                .filter(Objects::nonNull)
                .map(entity -> entity.toDomain())
                .toList();
    }

    @Override
    public List<Transaction> findAllByCategory(Category category) {
        var entities = transactionEntityRepository.findAllByCategory(category);
        return entities.stream()
                .filter(Objects::nonNull)
                .map(entity -> entity.toDomain())
                .toList();
    }

    @Override
    public Transaction findById(TransactionId id) {
        var entity = transactionEntityRepository.findById(id.uuid());
        return entity.map(e -> e.toDomain()).orElse(null);
    }
    
}
