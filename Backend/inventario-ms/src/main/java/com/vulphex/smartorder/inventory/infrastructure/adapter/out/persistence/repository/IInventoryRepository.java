package com.vulphex.smartorder.inventory.infrastructure.adapter.out.persistence.repository;

import com.vulphex.smartorder.inventory.infrastructure.adapter.out.persistence.entity.InventoryEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IInventoryRepository extends MongoRepository<InventoryEntity, String> {
    Optional<InventoryEntity> findByProductUuid(String productUuid);
    boolean existsByProductUuid(String productUuid);
}
