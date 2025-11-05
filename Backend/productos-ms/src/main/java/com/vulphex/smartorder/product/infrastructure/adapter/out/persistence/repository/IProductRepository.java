package com.vulphex.smartorder.product.infrastructure.adapter.out.persistence.repository;

import com.vulphex.smartorder.product.infrastructure.adapter.out.persistence.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IProductRepository extends MongoRepository<ProductEntity, String> {

    Optional<ProductEntity> findByUuid(String uuid);
    void deleteByUuid(String uuid);
    boolean existsByUuid(String uuid);
    Page<ProductEntity> findAll(Pageable pageable);

}
