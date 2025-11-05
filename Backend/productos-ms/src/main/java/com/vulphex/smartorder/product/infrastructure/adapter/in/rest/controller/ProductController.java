package com.vulphex.smartorder.product.infrastructure.adapter.in.rest.controller;

import com.vulphex.smartorder.product.application.port.IProductUseCase;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.request.ProductRequestDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.port.IProductApi;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
@AllArgsConstructor
public class ProductController implements IProductApi {

    private final IProductUseCase productUseCase;

    @Override
    @PostMapping
    public ResponseEntity<?> createProduct(@Valid @RequestBody ProductRequestDTO requestDTO) {
        return ResponseEntity.ok().body(productUseCase.createProduct(requestDTO));
    }

    @Override
    @GetMapping("/{uuid}")
    public ResponseEntity<?> getProductByUuid(@PathVariable String uuid) {
        return ResponseEntity.ok().body(productUseCase.getProductByUuid(uuid));
    }

    @Override
    @GetMapping("/{page}/{size}")
    public ResponseEntity<?> getAllProducts(@PathVariable int page, @PathVariable int size) {
        return ResponseEntity.ok().body(productUseCase.getAllProducts(page, size));
    }

    @Override
    @DeleteMapping("/{uuid}")
    public ResponseEntity<?> deleteProduct(@PathVariable String uuid) {
        productUseCase.deleteProduct(uuid);
        return ResponseEntity.noContent().build();
    }

    @Override
    @PatchMapping
    public ResponseEntity<?> updateProduct(@Valid @RequestBody ProductRequestDTO requestDTO) {
        return ResponseEntity.ok().body(productUseCase.updateProduct(requestDTO));
    }

}