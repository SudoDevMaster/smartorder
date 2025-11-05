package com.vulphex.smartorder.inventory.infrastructure.adapter.out.persistence.mapper;

import com.vulphex.smartorder.inventory.domain.model.Inventory;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.request.InventoryRequestDTO;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.response.InventoryResponseDTO;
import com.vulphex.smartorder.inventory.infrastructure.adapter.out.persistence.entity.InventoryEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IInventoryMapper {

    InventoryResponseDTO toDTO(Inventory inventory);
    InventoryEntity toEntity(Inventory inventory);
    Inventory toDomain(InventoryEntity entity);
    Inventory toDomainRequest(InventoryRequestDTO dto);

}