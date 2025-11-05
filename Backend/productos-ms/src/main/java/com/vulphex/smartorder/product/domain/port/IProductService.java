package com.vulphex.smartorder.product.domain.port;

import com.vulphex.smartorder.product.domain.model.Product;

public interface IProductService {
    Product createProduct(Product product);
    Product updateProduct(Product productSaved, Product productUpdate);
}
