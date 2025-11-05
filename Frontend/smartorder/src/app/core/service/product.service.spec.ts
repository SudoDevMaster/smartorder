import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ProductsService } from './product.service';
import { environment } from 'src/app/enviroment/enviroment';
import { ProductResponseDTO } from '../model/product-response.model';
import { ProductPaginationResponseDTO } from '../model/product-pagination-response.model';

describe('ProductsService', () => {
  let service: ProductsService;
  let httpTestingController: HttpTestingController;
  const baseUrl = environment.apiProductsUrl;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ProductsService]
    });
    service = TestBed.inject(ProductsService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('getAll', () => {
    it('should return products with default pagination', () => {
      const mockResponse: ProductPaginationResponseDTO<ProductResponseDTO> = {
        content: [
          {
            uuid: '123',
            name: 'Test Product',
            description: 'Test Description',
            category: 'Electronics',
            price: 99.99,
            quantity: 10,
            createdAt: '2023-01-01T00:00:00Z',
            attributes: {}
          }
        ],
        totalElements: 1,
        totalPages: 1,
        page: 0,
        size: 10
      };

      service.getAll().subscribe(response => {
        expect(response).toEqual(mockResponse);
        expect(response.content.length).toBe(1);
        expect(response.content[0].name).toBe('Test Product');
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${0}/${10}`);
      expect(req.request.method).toBe('GET');
      req.flush(mockResponse);
    });

    it('should return products with custom pagination', () => {
      const page = 2;
      const size = 5;
      const mockResponse: ProductPaginationResponseDTO<ProductResponseDTO> = {
        content: [],
        totalElements: 15,
        totalPages: 3,
        page: page,
        size: size
      };

      service.getAll(page, size).subscribe(response => {
        expect(response.page).toBe(page);
        expect(response.size).toBe(size);
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${page}/${size}`);
      expect(req.request.method).toBe('GET');
      req.flush(mockResponse);
    });
  });

  describe('getById', () => {
    it('should return a single product', () => {
      const productId = '123';
      const mockProduct: ProductResponseDTO = {
        uuid: productId,
        name: 'Test Product',
        description: 'Test Description',
        category: 'Electronics',
        price: 99.99,
        quantity: 5,
        createdAt: '2023-01-01T00:00:00Z',
        attributes: { color: 'red', size: 'medium' }
      };

      service.getById(productId).subscribe(product => {
        expect(product).toEqual(mockProduct);
        expect(product.uuid).toBe(productId);
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${productId}`);
      expect(req.request.method).toBe('GET');
      req.flush(mockProduct);
    });
  });

  describe('createProduct', () => {
    it('should create a new product', () => {
      const newProduct = {
        name: 'New Product',
        description: 'New Description',
        category: 'Electronics',
        price: 199.99,
        attributes: {}
      };
      const mockResponse: ProductResponseDTO = {
        uuid: '456',
        name: 'New Product',
        description: 'New Description',
        category: 'Electronics',
        price: 199.99,
        quantity: 0,
        createdAt: '2023-01-01T00:00:00Z',
        attributes: {}
      };

      service.createProduct(newProduct).subscribe(product => {
        expect(product).toEqual(mockResponse);
        expect(product.uuid).toBeDefined();
      });

      const req = httpTestingController.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(newProduct);
      req.flush(mockResponse);
    });
  });

  describe('updateProduct', () => {
    it('should update an existing product', () => {
      const updatedProduct = {
        uuid: '123',
        name: 'Updated Product',
        description: 'Updated Description',
        category: 'Electronics',
        price: 299.99,
        attributes: {}
      };
      const mockResponse: ProductResponseDTO = {
        uuid: '123',
        name: 'Updated Product',
        description: 'Updated Description',
        category: 'Electronics',
        price: 299.99,
        quantity: 10,
        createdAt: '2023-01-01T00:00:00Z',
        attributes: {}
      };

      service.updateProduct(updatedProduct).subscribe(product => {
        expect(product).toEqual(mockResponse);
        expect(product.name).toBe('Updated Product');
      });

      const req = httpTestingController.expectOne(baseUrl);
      expect(req.request.method).toBe('PATCH');
      expect(req.request.body).toEqual(updatedProduct);
      req.flush(mockResponse);
    });
  });

  describe('deleteProduct', () => {
    it('should delete a product', () => {
      const productId = '123';

      service.deleteProduct(productId).subscribe(response => {
        expect(response).toBeNull();
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${productId}`);
      expect(req.request.method).toBe('DELETE');
      req.flush(null);
    });
  });

  describe('error handling', () => {
    it('should handle HTTP errors gracefully', () => {
      const productId = 'non-existent';

      service.getById(productId).subscribe({
        next: () => fail('Expected an error, not a successful response'),
        error: (error) => {
          expect(error).toBeDefined();
        }
      });

      const req = httpTestingController.expectOne(`${baseUrl}/${productId}`);
      req.flush('Product not found', { status: 404, statusText: 'Not Found' });
    });
  });
});
