package com.vulphex.smartorder.product.infrastructure.adapter.out.persistence.mapper;

import com.vulphex.smartorder.product.domain.model.Product;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.request.ProductRequestDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.response.ProductPaginationResponseDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.response.ProductResponseDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.out.persistence.entity.ProductEntity;
import org.mapstruct.*;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IProductMapper {

    Product toDomain(ProductRequestDTO dto);

    ProductEntity toEntity(Product product);

    Product toDomain(ProductEntity entity);

    ProductResponseDTO toResponse(Product product);

    List<ProductResponseDTO> toResponseList(List<ProductEntity> entities);

    default ProductPaginationResponseDTO<ProductResponseDTO> toPaginationResponse(Page<ProductEntity> page) {
        return ProductPaginationResponseDTO.<ProductResponseDTO>builder()
                .content(page.getContent().stream()
                        .map(this::toDomain)
                        .map(this::toResponse)
                        .toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}