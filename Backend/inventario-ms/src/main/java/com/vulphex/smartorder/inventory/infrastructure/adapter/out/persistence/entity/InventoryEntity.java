package com.vulphex.smartorder.inventory.infrastructure.adapter.out.persistence.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

@Getter
@Setter
@Document(collection = "inventory")
public class InventoryEntity {
    @Id
    private String id;
    @Indexed(unique = true)
    private String uuid;
    @Field("product_uuid")
    private String productUuid;
    private String category;
    private Double quantity;
    @Field("reserved_quantity")
    private Double reservedQuantity;
    @Field("ware_house_location")
    private String wareHouseLocation;
    private String status;
    @CreatedDate
    @Field("created_at")
    private Instant createdAt;
    @LastModifiedDate
    @Field("updated_at")
    private Instant updatedAt;
}