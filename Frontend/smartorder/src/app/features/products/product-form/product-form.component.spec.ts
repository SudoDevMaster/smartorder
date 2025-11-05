import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule, FormBuilder } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';

import { ProductFormComponent } from './product-form.component';
import { ProductsService } from 'src/app/core/service/product.service';
import { InventoryService } from 'src/app/core/service/inventory.service';
import { ProductResponseDTO } from 'src/app/core/model/product-response.model';

describe('ProductFormComponent', () => {
  let component: ProductFormComponent;
  let fixture: ComponentFixture<ProductFormComponent>;
  let productService: jasmine.SpyObj<ProductsService>;
  let inventoryService: jasmine.SpyObj<InventoryService>;
  let dialogRef: jasmine.SpyObj<MatDialogRef<ProductFormComponent>>;

  const mockProduct: ProductResponseDTO = {
    uuid: '123',
    name: 'Test Product',
    description: 'Test Description',
    category: 'Electronics',
    price: 99.99,
    quantity: 10,
    createdAt: '2023-01-01T00:00:00Z',
    attributes: { color: 'red', size: 'medium' }
  };

  beforeEach(async () => {
    const productServiceSpy = jasmine.createSpyObj('ProductsService', ['createProduct', 'updateProduct']);
    const inventoryServiceSpy = jasmine.createSpyObj('InventoryService', ['createInventoryRecord']);
    const dialogRefSpy = jasmine.createSpyObj('MatDialogRef', ['close']);

    await TestBed.configureTestingModule({
      declarations: [ProductFormComponent],
      imports: [
        ReactiveFormsModule,
        MatFormFieldModule,
        MatInputModule,
        MatButtonModule,
        MatSelectModule,
        NoopAnimationsModule
      ],
      providers: [
        FormBuilder,
        { provide: ProductsService, useValue: productServiceSpy },
        { provide: InventoryService, useValue: inventoryServiceSpy },
        { provide: MatDialogRef, useValue: dialogRefSpy },
        { provide: MAT_DIALOG_DATA, useValue: null }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ProductFormComponent);
    component = fixture.componentInstance;
    productService = TestBed.inject(ProductsService) as jasmine.SpyObj<ProductsService>;
    inventoryService = TestBed.inject(InventoryService) as jasmine.SpyObj<InventoryService>;
    dialogRef = TestBed.inject(MatDialogRef) as jasmine.SpyObj<MatDialogRef<ProductFormComponent>>;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize form with empty values for new product', () => {
    component.ngOnInit();

    expect(component.form.value.uuid).toBeNull();
    expect(component.form.value.name).toBe('');
    expect(component.form.value.description).toBe('');
    expect(component.form.value.category).toBe('');
    expect(component.form.value.price).toBeNull();
    expect(component.form.value.quantity).toBe(1);
    expect(component.form.value.attributes).toEqual([{ key: '', value: '' }]); // Should have 1 default empty attribute
  });

  it('should initialize form with provided data for editing', () => {
    component.data = mockProduct;
    component.ngOnInit();

    expect(component.form.value.uuid).toBe(mockProduct.uuid);
    expect(component.form.value.name).toBe(mockProduct.name);
    expect(component.form.value.description).toBe(mockProduct.description);
    expect(component.form.value.category).toBe(mockProduct.category);
    expect(component.form.value.price).toBe(mockProduct.price);
    expect(component.form.value.quantity).toBe(mockProduct.quantity);
  });

  it('should populate attributes array from data', () => {
    component.data = mockProduct;
    component.ngOnInit();

    expect(component.attributes.length).toBe(2);
    expect(component.attributes.at(0)?.value).toEqual({ key: 'color', value: 'red' });
    expect(component.attributes.at(1)?.value).toEqual({ key: 'size', value: 'medium' });
  });

  it('should add default empty attribute when no data provided', () => {
    component.ngOnInit();

    expect(component.attributes.length).toBe(1);
    expect(component.attributes.at(0)?.value).toEqual({ key: '', value: '' });
  });

  describe('form validation', () => {
    beforeEach(() => {
      component.ngOnInit();
    });

    it('should require name field', () => {
      const nameControl = component.form.get('name');
      expect(nameControl?.valid).toBeFalsy();

      nameControl?.setValue('Test Product');
      expect(nameControl?.valid).toBeTruthy();
    });

    it('should require description field', () => {
      const descriptionControl = component.form.get('description');
      expect(descriptionControl?.valid).toBeFalsy();

      descriptionControl?.setValue('Test Description');
      expect(descriptionControl?.valid).toBeTruthy();
    });

    it('should require category field', () => {
      const categoryControl = component.form.get('category');
      expect(categoryControl?.valid).toBeFalsy();

      categoryControl?.setValue('Electronics');
      expect(categoryControl?.valid).toBeTruthy();
    });

    it('should require price with minimum value', () => {
      const priceControl = component.form.get('price');
      expect(priceControl?.valid).toBeFalsy();

      priceControl?.setValue(0.05);
      expect(priceControl?.valid).toBeFalsy();

      priceControl?.setValue(0.1);
      expect(priceControl?.valid).toBeTruthy();
    });

    it('should require quantity with minimum value', () => {
      const quantityControl = component.form.get('quantity');
      expect(quantityControl?.valid).toBeTruthy(); // defaults to 1

      quantityControl?.setValue(0);
      expect(quantityControl?.valid).toBeFalsy();

      quantityControl?.setValue(1);
      expect(quantityControl?.valid).toBeTruthy();
    });
  });

  describe('attributes management', () => {
    beforeEach(() => {
      component.ngOnInit();
    });

    it('should add new attribute', () => {
      const initialLength = component.attributes.length;
      component.addAttribute('color', 'blue');

      expect(component.attributes.length).toBe(initialLength + 1);
      expect(component.attributes.at(-1)?.value).toEqual({ key: 'color', value: 'blue' });
    });

    it('should remove attribute at index', () => {
      component.addAttribute('attr1', 'value1');
      component.addAttribute('attr2', 'value2');
      const initialLength = component.attributes.length;

      component.removeAttribute(0);

      expect(component.attributes.length).toBe(initialLength - 1);
    });

    it('should get attributes FormArray', () => {
      const attributesArray = component.attributes;
      expect(attributesArray).toBeDefined();
      expect(attributesArray.length).toBeGreaterThan(0);
    });
  });

  describe('save method', () => {
    beforeEach(() => {
      component.ngOnInit();
      // Fill form with valid data
      component.form.patchValue({
        name: 'Test Product',
        description: 'Test Description',
        category: 'Electronics',
        price: 99.99,
        quantity: 10
      });
    });

    it('should update existing product', () => {
      component.form.patchValue({ uuid: '123' });
      productService.updateProduct.and.returnValue(of(mockProduct));

      component.save();

      expect(productService.updateProduct).toHaveBeenCalled();
      expect(inventoryService.createInventoryRecord).not.toHaveBeenCalled();
      expect(dialogRef.close).toHaveBeenCalled();
    });

    it('should create new product and inventory record', () => {
      const createdProduct = { ...mockProduct, uuid: '456' };
      const mockInventoryResponse = {
        uuid: 'inv-456',
        productUuid: '456',
        category: 'Electronics',
        quantity: 10,
        reservedQuantity: 2,
        wareHouseLocation: 'ALMACEN_PRINCIPAL',
        status: 'ACTIVE'
      };
      productService.createProduct.and.returnValue(of(createdProduct));
      inventoryService.createInventoryRecord.and.returnValue(of(mockInventoryResponse));

      component.save();

      expect(productService.createProduct).toHaveBeenCalled();
      expect(inventoryService.createInventoryRecord).toHaveBeenCalledWith({
        productUuid: '456',
        category: 'Electronics',
        quantity: 10,
        reservedQuantity: 2,
        wareHouseLocation: 'ALMACEN_PRINCIPAL'
      });
      expect(dialogRef.close).toHaveBeenCalled();
    });

    it('should transform attributes correctly', () => {
      component.addAttribute('color', 'red');
      component.addAttribute('size', 'large');
      productService.updateProduct.and.returnValue(of(mockProduct));
      component.form.patchValue({ uuid: '123' });

      component.save();

      const expectedCall = productService.updateProduct.calls.argsFor(0)[0];
      expect(expectedCall.attributes).toEqual({
        '': '', // from default empty attribute
        color: 'red',
        size: 'large'
      });
    });
  });

  describe('dialog integration', () => {
    it('should close dialog after successful save', () => {
      component.ngOnInit();
      component.form.patchValue({
        uuid: '123',
        name: 'Test',
        description: 'Test',
        category: 'Test',
        price: 10,
        quantity: 1
      });
      productService.updateProduct.and.returnValue(of(mockProduct));

      component.save();

      expect(dialogRef.close).toHaveBeenCalled();
    });
  });
});
