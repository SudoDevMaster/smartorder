export interface InventoryRequestDTO {
  productUuid: string;
  category: string;
  quantity: number;
  reservedQuantity: number;
  wareHouseLocation: string;
}
