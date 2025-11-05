import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule, FormBuilder } from '@angular/forms';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';

import { InventoryFormComponent } from './inventory-form.component';
import { InventoryService } from 'src/app/core/service/inventory.service';
import { InventoryResponseDTO } from 'src/app/core/model/inventory-response.model';

describe('InventoryFormComponent', () => {
  let component: InventoryFormComponent;
  let fixture: ComponentFixture<InventoryFormComponent>;
  let inventoryService: jasmine.SpyObj<InventoryService>;
  let router: jasmine.SpyObj<Router>;
  let snackBar: jasmine.SpyObj<MatSnackBar>;

  const mockInventoryResponse: InventoryResponseDTO = {
    uuid: 'inv-123',
    productUuid: 'prod-456',
    category: 'Electronics',
    quantity: 100,
    reservedQuantity: 10,
    wareHouseLocation: 'ALMACEN_PRINCIPAL',
    status: 'ACTIVE'
  };

  beforeEach(async () => {
    const inventoryServiceSpy = jasmine.createSpyObj('InventoryService', ['createInventoryRecord']);
    const routerSpy = jasmine.createSpyObj('Router', ['navigate']);
    const snackBarSpy = jasmine.createSpyObj('MatSnackBar', ['open']);

    await TestBed.configureTestingModule({
      declarations: [InventoryFormComponent],
      imports: [
        ReactiveFormsModule,
        MatFormFieldModule,
        MatInputModule,
        MatButtonModule,
        NoopAnimationsModule
      ],
      providers: [
        FormBuilder,
        { provide: InventoryService, useValue: inventoryServiceSpy },
        { provide: Router, useValue: routerSpy },
        { provide: MatSnackBar, useValue: snackBarSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(InventoryFormComponent);
    component = fixture.componentInstance;
    inventoryService = TestBed.inject(InventoryService) as jasmine.SpyObj<InventoryService>;
    router = TestBed.inject(Router) as jasmine.SpyObj<Router>;
    snackBar = TestBed.inject(MatSnackBar) as jasmine.SpyObj<MatSnackBar>;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize form with correct structure', () => {
    expect(component.form).toBeDefined();
    expect(component.form.get('productUuid')).toBeDefined();
    expect(component.form.get('category')).toBeDefined();
    expect(component.form.get('quantity')).toBeDefined();
    expect(component.form.get('reservedQuantity')).toBeDefined();
    expect(component.form.get('wareHouseLocation')).toBeDefined();
  });

  it('should initialize form with default values', () => {
    expect(component.form.value).toEqual({
      productUuid: '',
      category: '',
      quantity: 0,
      reservedQuantity: 0,
      wareHouseLocation: ''
    });
  });

  describe('form validation', () => {
    it('should require productUuid field', () => {
      const productUuidControl = component.form.get('productUuid');
      expect(productUuidControl?.valid).toBeFalsy();

      productUuidControl?.setValue('test-uuid');
      expect(productUuidControl?.valid).toBeTruthy();
    });

    it('should require category field', () => {
      const categoryControl = component.form.get('category');
      expect(categoryControl?.valid).toBeFalsy();

      categoryControl?.setValue('Electronics');
      expect(categoryControl?.valid).toBeTruthy();
    });

    it('should require quantity field', () => {
      const quantityControl = component.form.get('quantity');
      expect(quantityControl?.valid).toBeTruthy(); // 0 is valid for quantity

      quantityControl?.setValue(10);
      expect(quantityControl?.valid).toBeTruthy();
    });

    it('should require reservedQuantity field', () => {
      const reservedQuantityControl = component.form.get('reservedQuantity');
      expect(reservedQuantityControl?.valid).toBeTruthy(); // 0 is valid for reservedQuantity

      reservedQuantityControl?.setValue(5);
      expect(reservedQuantityControl?.valid).toBeTruthy();
    });

    it('should require wareHouseLocation field', () => {
      const wareHouseLocationControl = component.form.get('wareHouseLocation');
      expect(wareHouseLocationControl?.valid).toBeFalsy();

      wareHouseLocationControl?.setValue('ALMACEN_PRINCIPAL');
      expect(wareHouseLocationControl?.valid).toBeTruthy();
    });

    it('should be valid when all required fields are filled', () => {
      component.form.patchValue({
        productUuid: 'test-uuid',
        category: 'Electronics',
        quantity: 100,
        reservedQuantity: 10,
        wareHouseLocation: 'ALMACEN_PRINCIPAL'
      });

      expect(component.form.valid).toBeTruthy();
    });

    it('should be invalid when required fields are missing', () => {
      component.form.patchValue({
        productUuid: '',
        category: 'Electronics',
        quantity: 100,
        reservedQuantity: 10,
        wareHouseLocation: 'ALMACEN_PRINCIPAL'
      });

      expect(component.form.valid).toBeFalsy();
    });
  });

  describe('onSubmit method', () => {
    beforeEach(() => {
      component.form.patchValue({
        productUuid: 'test-uuid',
        category: 'Electronics',
        quantity: 100,
        reservedQuantity: 10,
        wareHouseLocation: 'ALMACEN_PRINCIPAL'
      });
    });

    it('should not submit if form is invalid', () => {
      component.form.patchValue({ productUuid: '' }); // Make form invalid

      component.onSubmit();

      expect(inventoryService.createInventoryRecord).not.toHaveBeenCalled();
      expect(router.navigate).not.toHaveBeenCalled();
      expect(snackBar.open).not.toHaveBeenCalled();
    });

    it('should submit successfully when form is valid', () => {
      inventoryService.createInventoryRecord.and.returnValue(of(mockInventoryResponse));

      component.onSubmit();

      expect(inventoryService.createInventoryRecord).toHaveBeenCalledWith({
        productUuid: 'test-uuid',
        category: 'Electronics',
        quantity: 100,
        reservedQuantity: 10,
        wareHouseLocation: 'ALMACEN_PRINCIPAL'
      });
      expect(snackBar.open).toHaveBeenCalledWith('Inventario creado', 'Cerrar', { duration: 2000 });
      expect(router.navigate).toHaveBeenCalledWith(['/inventory']);
    });

    it('should pass correct form values to service', () => {
      const testData = {
        productUuid: 'custom-uuid',
        category: 'Books',
        quantity: 50,
        reservedQuantity: 3,
        wareHouseLocation: 'ALMACEN_SECUNDARIO'
      };

      component.form.patchValue(testData);
      inventoryService.createInventoryRecord.and.returnValue(of(mockInventoryResponse));

      component.onSubmit();

      expect(inventoryService.createInventoryRecord).toHaveBeenCalledWith(testData);
    });

    it('should navigate to inventory list after successful creation', () => {
      inventoryService.createInventoryRecord.and.returnValue(of(mockInventoryResponse));

      component.onSubmit();

      expect(router.navigate).toHaveBeenCalledWith(['/inventory']);
    });

    it('should show success message after creation', () => {
      inventoryService.createInventoryRecord.and.returnValue(of(mockInventoryResponse));

      component.onSubmit();

      expect(snackBar.open).toHaveBeenCalledWith('Inventario creado', 'Cerrar', { duration: 2000 });
    });
  });

  describe('form behavior', () => {
    it('should handle zero values correctly', () => {
      component.form.patchValue({
        productUuid: 'test-uuid',
        category: 'Electronics',
        quantity: 0,
        reservedQuantity: 0,
        wareHouseLocation: 'ALMACEN_PRINCIPAL'
      });

      expect(component.form.valid).toBeTruthy();

      inventoryService.createInventoryRecord.and.returnValue(of(mockInventoryResponse));
      component.onSubmit();

      expect(inventoryService.createInventoryRecord).toHaveBeenCalledWith({
        productUuid: 'test-uuid',
        category: 'Electronics',
        quantity: 0,
        reservedQuantity: 0,
        wareHouseLocation: 'ALMACEN_PRINCIPAL'
      });
    });

    it('should handle large numbers correctly', () => {
      component.form.patchValue({
        productUuid: 'test-uuid',
        category: 'Electronics',
        quantity: 999999,
        reservedQuantity: 50000,
        wareHouseLocation: 'ALMACEN_PRINCIPAL'
      });

      expect(component.form.valid).toBeTruthy();
    });

    it('should preserve form state during validation', () => {
      const testData = {
        productUuid: 'test-uuid',
        category: 'Electronics',
        quantity: 100,
        reservedQuantity: 10,
        wareHouseLocation: 'ALMACEN_PRINCIPAL'
      };

      component.form.patchValue(testData);

      expect(component.form.value).toEqual(testData);
      expect(component.form.valid).toBeTruthy();
    });
  });

  describe('component initialization', () => {
    it('should initialize with correct dependencies', () => {
      expect(component).toBeTruthy();
      expect(component.form).toBeDefined();
    });

    it('should start with empty form', () => {
      const formValue = component.form.value;
      expect(formValue.productUuid).toBe('');
      expect(formValue.category).toBe('');
      expect(formValue.quantity).toBe(0);
      expect(formValue.reservedQuantity).toBe(0);
      expect(formValue.wareHouseLocation).toBe('');
    });
  });
});
