package com.vulphex.smartorder.inventory.domain.port;

import com.vulphex.smartorder.inventory.domain.model.Inventory;

public interface IInventoryService {
    Inventory updateInventory(Inventory inventory, Double valueUpdateInventory, Double productQuantity);
    Inventory createInventory(Inventory inventory);
}
