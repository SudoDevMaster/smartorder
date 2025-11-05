package com.vulphex.smartorder.product.domain.service;

import com.vulphex.smartorder.product.domain.model.Product;
import com.vulphex.smartorder.product.domain.port.IProductService;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@Log4j2
public class ProductService implements IProductService {
    @Override
    public Product createProduct(Product product) {
        product.validateGeneralFields();
        product.validateAttributes();
        product.verifyStock();
        product.createUUID();
        return product;
    }

    @Override
    public Product updateProduct(Product productSaved, Product productUpdate) {
        productSaved.updateData(productUpdate);
        productSaved.validateGeneralFields();
        productSaved.validateAttributes();
        productSaved.verifyStock();
        return productSaved;
    }
}
