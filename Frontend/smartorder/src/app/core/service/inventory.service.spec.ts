import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { InventoryService } from './inventory.service';
import { environment } from 'src/app/enviroment/enviroment';
import { InventoryResponseDTO } from '../model/inventory-response.model';

describe('InventoryService', () => {
  let service: InventoryService;
  let httpTestingController: HttpTestingController;
  const baseUrl = environment.apiInventoryUrl;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [InventoryService]
    });
    service = TestBed.inject(InventoryService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('getInventoryByProductId', () => {
    it('should return inventory for a specific product', () => {
      const productUuid = '123-456-789';
      const mockInventory: InventoryResponseDTO = {
        uuid: 'inv-123',
        productUuid: productUuid,
        category: 'Electronics',
        quantity: 50,
        reservedQuantity: 5,
        wareHouseLocation: 'ALMACEN_PRINCIPAL',
        status: 'ACTIVE'
      };

      service.getInventoryByProductId(productUuid).subscribe(inventory => {
        expect(inventory).toEqual(mockInventory);
        expect(inventory.productUuid).toBe(productUuid);
        expect(inventory.quantity).toBe(50);
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${productUuid}`);
      expect(req.request.method).toBe('GET');
      req.flush(mockInventory);
    });

    it('should handle non-existent product gracefully', () => {
      const productUuid = 'non-existent';

      service.getInventoryByProductId(productUuid).subscribe({
        next: () => fail('Expected an error, not a successful response'),
        error: (error) => {
          expect(error).toBeDefined();
        }
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${productUuid}`);
      req.flush('Inventory not found', { status: 404, statusText: 'Not Found' });
    });
  });

  describe('updateQuantity', () => {
    it('should update product quantity successfully', () => {
      const productId = '123-456-789';
      const newQuantity = 25;

      service.updateQuantity(productId, newQuantity).subscribe(response => {
        expect(response).toBe('Inventory updated successfully');
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${productId}?valueUpdateInventory=${newQuantity}`);
      expect(req.request.method).toBe('PATCH');
      expect(req.request.body).toEqual({});
      expect(req.request.responseType).toBe('text');
      req.flush('Inventory updated successfully');
    });

    it('should handle quantity update with zero value', () => {
      const productId = '123-456-789';
      const newQuantity = 0;

      service.updateQuantity(productId, newQuantity).subscribe(response => {
        expect(response).toBe('Inventory updated successfully');
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${productId}?valueUpdateInventory=${newQuantity}`);
      expect(req.request.method).toBe('PATCH');
      expect(req.request.body).toEqual({});
      expect(req.request.responseType).toBe('text');
      req.flush('Inventory updated successfully');
    });

    it('should handle negative quantity updates', () => {
      const productId = '123-456-789';
      const newQuantity = -5;

      service.updateQuantity(productId, newQuantity).subscribe({
        next: (response) => {
          // Algunos sistemas pueden permitir cantidades negativas
          expect(response).toBeDefined();
        },
        error: (error) => {
          // O pueden rechazarlas
          expect(error).toBeDefined();
        }
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${productId}?valueUpdateInventory=${newQuantity}`);
      expect(req.request.method).toBe('PATCH');
      expect(req.request.body).toEqual({});
      // Simular error de validación
      req.flush('Invalid quantity', { status: 400, statusText: 'Bad Request' });
    });
  });

  describe('createInventoryRecord', () => {
    it('should create a new inventory record successfully', () => {
      const inventoryData = {
        productUuid: '123-456-789',
        category: 'Electronics',
        quantity: 100,
        reservedQuantity: 0,
        wareHouseLocation: 'ALMACEN_PRINCIPAL'
      };

      const mockResponse: InventoryResponseDTO = {
        uuid: 'inv-new-123',
        productUuid: inventoryData.productUuid,
        category: inventoryData.category,
        quantity: inventoryData.quantity,
        reservedQuantity: inventoryData.reservedQuantity,
        wareHouseLocation: inventoryData.wareHouseLocation,
        status: 'ACTIVE'
      };

      service.createInventoryRecord(inventoryData).subscribe(inventory => {
        expect(inventory).toEqual(mockResponse);
        expect(inventory.uuid).toBeDefined();
        expect(inventory.productUuid).toBe(inventoryData.productUuid);
        expect(inventory.quantity).toBe(inventoryData.quantity);
      });

      const req = httpTestingController.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(inventoryData);
      req.flush(mockResponse);
    });

    it('should handle inventory creation with minimal data', () => {
      const inventoryData = {
        productUuid: '123-456-789',
        category: 'Books',
        quantity: 1,
        reservedQuantity: 0,
        wareHouseLocation: 'ALMACEN_SECUNDARIO'
      };

      const mockResponse: InventoryResponseDTO = {
        uuid: 'inv-minimal-123',
        productUuid: inventoryData.productUuid,
        category: inventoryData.category,
        quantity: inventoryData.quantity,
        reservedQuantity: inventoryData.reservedQuantity,
        wareHouseLocation: inventoryData.wareHouseLocation,
        status: 'ACTIVE'
      };

      service.createInventoryRecord(inventoryData).subscribe(inventory => {
        expect(inventory.category).toBe('Books');
        expect(inventory.wareHouseLocation).toBe('ALMACEN_SECUNDARIO');
      });

      const req = httpTestingController.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      req.flush(mockResponse);
    });

    it('should handle duplicate inventory creation error', () => {
      const inventoryData = {
        productUuid: 'existing-product-123',
        category: 'Electronics',
        quantity: 50,
        reservedQuantity: 0,
        wareHouseLocation: 'ALMACEN_PRINCIPAL'
      };

      service.createInventoryRecord(inventoryData).subscribe({
        next: () => fail('Expected an error for duplicate inventory'),
        error: (error) => {
          expect(error).toBeDefined();
        }
      });

      const req = httpTestingController.expectOne(baseUrl);
      req.flush('Inventory already exists for this product', {
        status: 409,
        statusText: 'Conflict'
      });
    });
  });

  describe('service integration', () => {
    it('should handle network connectivity issues', () => {
      const productUuid = '123-456-789';

      service.getInventoryByProductId(productUuid).subscribe({
        next: () => fail('Expected a network error'),
        error: (error) => {
          expect(error).toBeDefined();
        }
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${productUuid}`);
      req.error(new ProgressEvent('Network error'));
    });

    it('should handle server errors gracefully', () => {
      const productId = '123-456-789';
      const newQuantity = 10;

      service.updateQuantity(productId, newQuantity).subscribe({
        next: () => fail('Expected a server error'),
        error: (error) => {
          expect(error).toBeDefined();
        }
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${productId}?valueUpdateInventory=${newQuantity}`);
      req.flush('Internal Server Error', {
        status: 500,
        statusText: 'Internal Server Error'
      });
    });
  });
});
