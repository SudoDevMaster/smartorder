package com.vulphex.smartorder.inventory.application.out.port;

public interface IEventMessageUseCase {
    void sendInventoryEventMessage(String productUuid, int quantityDecrase, int quantityOriginalProduct, int quantityOriginalInventory);
}
