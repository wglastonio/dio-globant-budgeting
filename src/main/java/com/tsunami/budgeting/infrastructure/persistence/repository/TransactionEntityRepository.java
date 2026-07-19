package com.tsunami.budgeting.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.repository.CrudRepository;

import com.tsunami.budgeting.domain.Category;
import com.tsunami.budgeting.infrastructure.persistence.entity.TransactionEntity;

public interface TransactionEntityRepository extends CrudRepository<TransactionEntity, UUID> {

    List<TransactionEntity> findAll();
    List<TransactionEntity> findAllByCategory(Category category);
    Optional<TransactionEntity> findById(UUID id);
}
