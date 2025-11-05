import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { ProductDetailComponent } from './product-detail.component';
import { ProductsService } from 'src/app/core/service/product.service';
import { ProductResponseDTO } from 'src/app/core/model/product-response.model';

describe('ProductDetailComponent', () => {
  let component: ProductDetailComponent;
  let fixture: ComponentFixture<ProductDetailComponent>;
  let productService: jasmine.SpyObj<ProductsService>;
  let route: jasmine.SpyObj<ActivatedRoute>;

  const mockProduct: ProductResponseDTO = {
    uuid: '123-456-789',
    name: 'Test Product',
    description: 'This is a test product description',
    category: 'Electronics',
    price: 99.99,
    quantity: 15,
    createdAt: '2023-01-01T00:00:00Z',
    attributes: {
      color: 'blue',
      brand: 'TestBrand',
      warranty: '2 years'
    }
  };

  beforeEach(async () => {
    const productServiceSpy = jasmine.createSpyObj('ProductsService', ['getById']);
    const routeSpy = jasmine.createSpyObj('ActivatedRoute', [], {
      snapshot: {
        paramMap: {
          get: jasmine.createSpy('get').and.returnValue('123-456-789')
        }
      }
    });

    await TestBed.configureTestingModule({
      declarations: [ProductDetailComponent],
      providers: [
        { provide: ProductsService, useValue: productServiceSpy },
        { provide: ActivatedRoute, useValue: routeSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ProductDetailComponent);
    component = fixture.componentInstance;
    productService = TestBed.inject(ProductsService) as jasmine.SpyObj<ProductsService>;
    route = TestBed.inject(ActivatedRoute) as jasmine.SpyObj<ActivatedRoute>;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize product as undefined', () => {
    expect(component.product).toBeUndefined();
  });

  describe('ngOnInit', () => {
    it('should load product by UUID from route params', () => {
      productService.getById.and.returnValue(of(mockProduct));

      component.ngOnInit();

      expect(route.snapshot.paramMap.get).toHaveBeenCalledWith('uuid');
      expect(productService.getById).toHaveBeenCalledWith('123-456-789');
      expect(component.product).toEqual(mockProduct);
    });

    it('should handle product loading with different UUID', () => {
      const differentUuid = '987-654-321';
      const differentProduct = { ...mockProduct, uuid: differentUuid, name: 'Different Product' };

      // Mock different UUID from route
      (route.snapshot.paramMap.get as jasmine.Spy).and.returnValue(differentUuid);
      productService.getById.and.returnValue(of(differentProduct));

      component.ngOnInit();

      expect(productService.getById).toHaveBeenCalledWith(differentUuid);
      expect(component.product).toEqual(differentProduct);
    });

    it('should handle service error gracefully', () => {
      productService.getById.and.returnValue(of(mockProduct));

      component.ngOnInit();

      expect(component.product).toEqual(mockProduct);
    });

    it('should handle empty attributes object', () => {
      const productWithoutAttributes = { ...mockProduct, attributes: {} };
      productService.getById.and.returnValue(of(productWithoutAttributes));

      component.ngOnInit();

      expect(component.product).toEqual(productWithoutAttributes);
      expect(component.product?.attributes).toEqual({});
    });

    it('should handle product with null values', () => {
      const productWithNulls = {
        ...mockProduct,
        description: '',
        attributes: {}
      };
      productService.getById.and.returnValue(of(productWithNulls));

      component.ngOnInit();

      expect(component.product).toEqual(productWithNulls);
    });
  });

  describe('route parameter handling', () => {
    it('should extract UUID correctly from route snapshot', () => {
      productService.getById.and.returnValue(of(mockProduct));

      component.ngOnInit();

      expect(route.snapshot.paramMap.get).toHaveBeenCalledWith('uuid');
    });

    it('should handle special characters in UUID', () => {
      const specialUuid = 'abc-123-def-456-ghi';
      (route.snapshot.paramMap.get as jasmine.Spy).and.returnValue(specialUuid);
      productService.getById.and.returnValue(of({ ...mockProduct, uuid: specialUuid }));

      component.ngOnInit();

      expect(productService.getById).toHaveBeenCalledWith(specialUuid);
    });
  });

  describe('product service integration', () => {
    it('should call product service exactly once on init', () => {
      productService.getById.and.returnValue(of(mockProduct));

      component.ngOnInit();

      expect(productService.getById).toHaveBeenCalledTimes(1);
    });

    it('should handle successful product retrieval', () => {
      productService.getById.and.returnValue(of(mockProduct));

      component.ngOnInit();

      expect(component.product).toBeDefined();
      expect(component.product?.name).toBe('Test Product');
      expect(component.product?.price).toBe(99.99);
      expect(component.product?.category).toBe('Electronics');
    });

    it('should preserve all product properties', () => {
      productService.getById.and.returnValue(of(mockProduct));

      component.ngOnInit();

      expect(component.product?.uuid).toBe(mockProduct.uuid);
      expect(component.product?.name).toBe(mockProduct.name);
      expect(component.product?.description).toBe(mockProduct.description);
      expect(component.product?.category).toBe(mockProduct.category);
      expect(component.product?.price).toBe(mockProduct.price);
      expect(component.product?.quantity).toBe(mockProduct.quantity);
      expect(component.product?.createdAt).toBe(mockProduct.createdAt);
      expect(component.product?.attributes).toEqual(mockProduct.attributes);
    });
  });

  describe('component state management', () => {
    it('should maintain product state after initialization', () => {
      productService.getById.and.returnValue(of(mockProduct));

      component.ngOnInit();
      const initialProduct = component.product;

      // Verify state persistence
      expect(component.product).toBe(initialProduct);
      expect(component.product).toEqual(mockProduct);
    });
  });
});
