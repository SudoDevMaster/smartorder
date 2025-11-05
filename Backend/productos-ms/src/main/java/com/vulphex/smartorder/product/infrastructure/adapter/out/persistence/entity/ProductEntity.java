package com.vulphex.smartorder.product.infrastructure.adapter.out.persistence.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@Document(collection = "product")
public class ProductEntity {

    @Id
    private String id;
    @Indexed(unique = true)
    private String uuid;
    private String name;
    private String description;
    private String category;
    @Field("attributes")
    private Map<String, String> attributes;
    private Double price;
    private Double quantity;
    @Field("is_active")
    private boolean isActive;
    @CreatedDate
    @Field("created_at")
    private Instant createdAt;
    @LastModifiedDate
    @Field("updated_at")
    private Instant updatedAt;
}