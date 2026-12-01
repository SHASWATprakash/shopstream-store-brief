package com.shopstream.store.domain.repository;

import com.shopstream.store.domain.model.IdempotencyRecord;

import java.util.Optional;

public interface IdempotencyRecordRepository {
    Optional<IdempotencyRecord> findByKey(String key);

    IdempotencyRecord save(IdempotencyRecord record);
}
