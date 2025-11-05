export interface ProductResponseDTO {
  uuid: string;
  name: string;
  description: string;
  category: string;
  attributes: Record<string, string>;
  price: number;
  quantity: number;
  createdAt: string;
}
