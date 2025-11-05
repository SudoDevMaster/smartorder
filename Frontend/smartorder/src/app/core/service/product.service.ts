import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/app/enviroment/enviroment';
import { ProductPaginationResponseDTO } from '../model/product-pagination-response.model';
import { ProductResponseDTO } from '../model/product-response.model';

@Injectable({ providedIn: 'root' })
export class ProductsService {
  private baseUrl = environment.apiProductsUrl;

  constructor(private http: HttpClient) {}

  getAll(page = 0, size = 10): Observable<ProductPaginationResponseDTO<ProductResponseDTO>> {
    return this.http.get<ProductPaginationResponseDTO<ProductResponseDTO>>(`${this.baseUrl}/${page}/${size}`);
  }

  getById(id: string): Observable<ProductResponseDTO> {
    return this.http.get<ProductResponseDTO>(`${this.baseUrl}/${id}`);
  }

  createProduct(productData: any): Observable<ProductResponseDTO> {
    return this.http.post<ProductResponseDTO>(`${this.baseUrl}`, productData);
  }

  updateProduct(productData: any): Observable<ProductResponseDTO> {
    return this.http.patch<ProductResponseDTO>(`${this.baseUrl}`, productData);
  }

  deleteProduct(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
