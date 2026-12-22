import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/app/enviroment/enviroment';
import { InventoryResponseDTO } from '../model/inventory-response.model';

@Injectable({ providedIn: 'root' })
export class InventoryService {
  private baseUrl = environment.apiInventoryUrl;

  constructor(private http: HttpClient) {}

  getInventoryByProductId(productUuid: string): Observable<InventoryResponseDTO> {
  return this.http.get<InventoryResponseDTO>(`${this.baseUrl}/${productUuid}`);
 }

  updateQuantity(productId: string, quantity: number): Observable<string> {
  // El servicio responde con un mensaje de texto, no con JSON
  return this.http.patch(`${this.baseUrl}/${productId}?valueUpdateInventory=${quantity}`, {}, { responseType: 'text' });
  }

  createInventoryRecord(inventoryData: any): Observable<InventoryResponseDTO> {
    return this.http.post<InventoryResponseDTO>(`${this.baseUrl}`, inventoryData);
  }
}
