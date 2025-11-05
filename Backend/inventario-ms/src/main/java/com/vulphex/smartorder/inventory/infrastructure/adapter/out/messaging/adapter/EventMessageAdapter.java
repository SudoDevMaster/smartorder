package com.vulphex.smartorder.inventory.infrastructure.adapter.out.messaging.adapter;

import com.vulphex.smartorder.inventory.application.out.port.IEventMessageUseCase;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

@Component
@Log4j2
public class EventMessageAdapter implements IEventMessageUseCase {
    @Override
    public void sendInventoryEventMessage(String productUuid, int quantityDecrase, int quantityOriginalProduct, int quantityOriginalInventory) {
        log.info("Sending inventory event message - Product UUID: {}, Quantity Decrease: {}, Quantity Original: {} , Quantity Original Inventory: {}",
                productUuid, quantityDecrase, quantityOriginalProduct, quantityOriginalInventory);
    }
}
