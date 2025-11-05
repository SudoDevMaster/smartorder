package com.vulphex.smartorder.inventory.domain.service;

import com.vulphex.smartorder.inventory.domain.model.Inventory;
import com.vulphex.smartorder.inventory.domain.port.IInventoryService;
import org.springframework.stereotype.Service;

@Service
public class InventoryService implements IInventoryService {
    @Override
    public Inventory updateInventory(Inventory inventory, Double valueUpdateInventory, Double productQuantity) {
        inventory.validateGeneralFields();
        inventory.verifyStock();
        inventory.verifyStockWithProductQuantity(productQuantity);
        inventory.decreseQuantity(valueUpdateInventory);
        return inventory;
    }

    @Override
    public Inventory createInventory(Inventory inventory) {
        inventory.initialStatusDefault();
        inventory.validateGeneralFields();
        inventory.verifyStock();
        inventory.createUUIDIfNotExists();
        return inventory;
    }
}
