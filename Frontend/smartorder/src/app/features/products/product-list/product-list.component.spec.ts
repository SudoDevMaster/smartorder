import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatTableModule } from '@angular/material/table';
import { MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatCardModule } from '@angular/material/card';
import { FormsModule } from '@angular/forms';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';

import { ProductListComponent } from './product-list.component';
import { ProductsService } from 'src/app/core/service/product.service';
import { InventoryService } from 'src/app/core/service/inventory.service';
import { ProductResponseDTO } from 'src/app/core/model/product-response.model';
import { ProductPaginationResponseDTO } from 'src/app/core/model/product-pagination-response.model';

describe('ProductListComponent', () => {
  let component: ProductListComponent;
  let fixture: ComponentFixture<ProductListComponent>;
  let productsService: jasmine.SpyObj<ProductsService>;
  let inventoryService: jasmine.SpyObj<InventoryService>;
  let dialog: jasmine.SpyObj<MatDialog>;

  const mockProducts: ProductResponseDTO[] = [
    {
      uuid: '123',
      name: 'Test Product 1',
      description: 'Description 1',
      category: 'Electronics',
      price: 99.99,
      quantity: 10,
      createdAt: '2023-01-01T00:00:00Z',
      attributes: {}
    },
    {
      uuid: '456',
      name: 'Test Product 2',
      description: 'Description 2',
      category: 'Books',
      price: 19.99,
      quantity: 5,
      createdAt: '2023-01-01T00:00:00Z',
      attributes: {}
    }
  ];

  const mockPaginationResponse: ProductPaginationResponseDTO<ProductResponseDTO> = {
    content: mockProducts,
    page: 0,
    size: 10,
    totalElements: 2,
    totalPages: 1
  };

  beforeEach(async () => {
    const productsServiceSpy = jasmine.createSpyObj('ProductsService', ['getAll', 'deleteProduct']);
    const inventoryServiceSpy = jasmine.createSpyObj('InventoryService', ['updateQuantity', 'getInventoryByProductId']);
    const dialogSpy = jasmine.createSpyObj('MatDialog', ['open']);

    await TestBed.configureTestingModule({
      declarations: [ProductListComponent],
      imports: [
        MatTableModule,
        MatDialogModule,
        MatButtonModule,
        MatIconModule,
        MatInputModule,
        MatFormFieldModule,
        MatCardModule,
        FormsModule,
        NoopAnimationsModule
      ],
      providers: [
        { provide: ProductsService, useValue: productsServiceSpy },
        { provide: InventoryService, useValue: inventoryServiceSpy },
        { provide: MatDialog, useValue: dialogSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ProductListComponent);
    component = fixture.componentInstance;
    productsService = TestBed.inject(ProductsService) as jasmine.SpyObj<ProductsService>;
    inventoryService = TestBed.inject(InventoryService) as jasmine.SpyObj<InventoryService>;
    dialog = TestBed.inject(MatDialog) as jasmine.SpyObj<MatDialog>;

    productsService.getAll.and.returnValue(of(mockPaginationResponse));
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load products on init', () => {
    fixture.detectChanges();

    expect(productsService.getAll).toHaveBeenCalled();
    expect(component.dataSource.data).toEqual(mockProducts);
    expect(component.allProducts).toEqual(mockProducts);
  });

  it('should have correct display columns', () => {
    expect(component.displayedColumns).toEqual(['name', 'category', 'price', 'quantity', 'actions']);
  });

  describe('loadProducts', () => {
    it('should update dataSource and allProducts', () => {
      component.loadProducts();

      expect(productsService.getAll).toHaveBeenCalled();
      expect(component.dataSource.data).toEqual(mockProducts);
      expect(component.allProducts).toEqual(mockProducts);
    });
  });

  describe('editProduct', () => {
    it('should open dialog for editing existing product', () => {
      const mockDialogRef = { afterClosed: () => of(true) };
      dialog.open.and.returnValue(mockDialogRef as any);

      component.editProduct(mockProducts[0]);

      expect(dialog.open).toHaveBeenCalledWith(jasmine.any(Function), {
        width: '500px',
        data: mockProducts[0]
      });
    });

    it('should open dialog for creating new product', () => {
      const mockDialogRef = { afterClosed: () => of(true) };
      dialog.open.and.returnValue(mockDialogRef as any);

      component.editProduct();

      expect(dialog.open).toHaveBeenCalledWith(jasmine.any(Function), {
        width: '500px',
        data: undefined
      });
    });

    it('should reload products after dialog closes', () => {
      const mockDialogRef = { afterClosed: () => of(true) };
      dialog.open.and.returnValue(mockDialogRef as any);
      spyOn(component, 'loadProducts');

      component.editProduct(mockProducts[0]);

      expect(component.loadProducts).toHaveBeenCalled();
    });
  });

  describe('deleteProduct', () => {
    it('should delete product and reload list', () => {
      productsService.deleteProduct.and.returnValue(of(undefined));
      spyOn(component, 'loadProducts');

      component.deleteProduct('123');

      expect(productsService.deleteProduct).toHaveBeenCalledWith('123');
      expect(component.loadProducts).toHaveBeenCalled();
    });
  });

  describe('searchById', () => {
    beforeEach(() => {
      component.allProducts = mockProducts;
      component.dataSource.data = mockProducts;
    });

    it('should filter products by UUID', () => {
      component.searchId = '123';
      component.searchById();

      expect(component.dataSource.data).toEqual([mockProducts[0]]);
    });

    it('should return empty array for non-existent UUID', () => {
      component.searchId = 'non-existent';
      component.searchById();

      expect(component.dataSource.data).toEqual([]);
    });

    it('should return early if searchId is empty', () => {
      component.searchId = '';
      const initialData = component.dataSource.data;
      component.searchById();

      expect(component.dataSource.data).toBe(initialData);
    });
  });

  describe('resetSearch', () => {
    it('should reset search and restore all products', () => {
      component.allProducts = mockProducts;
      component.searchId = '123';
      component.dataSource.data = [mockProducts[0]];

      component.resetSearch();

      expect(component.searchId).toBe('');
      expect(component.dataSource.data).toEqual(mockProducts);
    });
  });

  describe('openBuyDialog', () => {
    beforeEach(() => {
      inventoryService.getInventoryByProductId.and.returnValue(of({
        uuid: 'inv-123',
        productUuid: '123',
        category: 'Electronics',
        quantity: 9,
        reservedQuantity: 3,
        wareHouseLocation: 'ALMACEN_PRINCIPAL',
        status: 'ACTIVE'
      }));
    });

    it('should open buy dialog and update quantity', () => {
      const mockDialogRef = { afterClosed: () => of(4) };
      dialog.open.and.returnValue(mockDialogRef as any);
      inventoryService.updateQuantity.and.returnValue(of('Inventory updated successfully'));
      spyOn(component, 'loadProducts');

      component.openBuyDialog(mockProducts[0]);

      expect(dialog.open).toHaveBeenCalledWith(jasmine.any(Function), {
        width: '400px',
        data: { ...mockProducts[0], quantity: 6 }
      });
      expect(inventoryService.updateQuantity).toHaveBeenCalledWith('123', 4);
      expect(component.loadProducts).toHaveBeenCalled();
    });

    it('should not update quantity if dialog is cancelled', () => {
      const mockDialogRef = { afterClosed: () => of(null) };
      dialog.open.and.returnValue(mockDialogRef as any);
      spyOn(component, 'loadProducts');

      component.openBuyDialog(mockProducts[0]);

      expect(inventoryService.updateQuantity).not.toHaveBeenCalled();
      expect(component.loadProducts).not.toHaveBeenCalled();
    });
  });

  describe('component initialization', () => {
    it('should initialize with empty data source', () => {
      const newComponent = new ProductListComponent(productsService, dialog, inventoryService);
      expect(newComponent.dataSource.data).toEqual([]);
      expect(newComponent.allProducts).toEqual([]);
      expect(newComponent.searchId).toBe('');
    });
  });
});
