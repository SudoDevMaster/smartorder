export interface InventoryResponseDTO {
  uuid: string;
  productUuid: string;
  category: string;
  quantity: number;
  reservedQuantity: number;
  wareHouseLocation: string;
  status: string;
}
