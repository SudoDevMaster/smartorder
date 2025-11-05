export interface ProductRequestDTO {
  uuid?: string;
  name: string;
  description: string;
  category: string;
  attributes: Record<string, string>;
  price: number;
  quantity: number;
}
