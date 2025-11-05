import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule, FormBuilder, FormsModule } from '@angular/forms';
import { MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of, throwError } from 'rxjs';

import { InventoryListComponent } from './inventory-list.component';
import { InventoryService } from 'src/app/core/service/inventory.service';
import { InventoryResponseDTO } from 'src/app/core/model/inventory-response.model';

describe('InventoryListComponent', () => {
  let component: InventoryListComponent;
  let fixture: ComponentFixture<InventoryListComponent>;
  let inventoryService: jasmine.SpyObj<InventoryService>;
  let dialog: jasmine.SpyObj<MatDialog>;

  const mockInventory: InventoryResponseDTO = {
    uuid: 'inv-123',
    productUuid: 'prod-456',
    category: 'Electronics',
    quantity: 25,
    reservedQuantity: 5,
    wareHouseLocation: 'ALMACEN_PRINCIPAL',
    status: 'ACTIVE'
  };

  beforeEach(async () => {
    const mockInventoryService = jasmine.createSpyObj('InventoryService', ['getInventoryByProductId']);
    const mockMatDialog = jasmine.createSpyObj('MatDialog', ['open']);
    const mockDialogRef = jasmine.createSpyObj('MatDialogRef', ['afterClosed']);
    mockDialogRef.afterClosed.and.returnValue(of(true));
    mockMatDialog.open.and.returnValue(mockDialogRef);

    await TestBed.configureTestingModule({
      declarations: [InventoryListComponent],
      imports: [
        ReactiveFormsModule,
        MatCardModule,
        MatFormFieldModule,
        MatInputModule,
        MatButtonModule,
        MatIconModule,
        MatDialogModule,
        FormsModule,
        NoopAnimationsModule
      ],
      providers: [
        { provide: InventoryService, useValue: mockInventoryService },
        { provide: MatDialog, useValue: mockMatDialog }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(InventoryListComponent);
    component = fixture.componentInstance;
    inventoryService = TestBed.inject(InventoryService) as jasmine.SpyObj<InventoryService>;
    dialog = TestBed.inject(MatDialog) as jasmine.SpyObj<MatDialog>;

    // Configure default spy return values to prevent undefined subscription errors
    inventoryService.getInventoryByProductId.and.returnValue(of(mockInventory));

    fixture.detectChanges();
  });

  afterEach(() => {
    fixture.destroy();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize with default values', () => {
    expect(component.result).toBeUndefined();
    expect(component.loading).toBeFalse();
    expect(component.notFound).toBeFalse();
    expect(component.form).toBeDefined();
  });

  describe('form validation', () => {
    it('should require productUuid field', () => {
      const productUuidControl = component.form.get('productUuid');
      expect(productUuidControl?.valid).toBeFalsy();

      productUuidControl?.setValue('12345');
      expect(productUuidControl?.valid).toBeTruthy();
    });

    it('should enforce minimum length for productUuid', () => {
      const productUuidControl = component.form.get('productUuid');

      productUuidControl?.setValue('123');
      expect(productUuidControl?.valid).toBeFalsy();

      productUuidControl?.setValue('12345');
      expect(productUuidControl?.valid).toBeTruthy();
    });
  });

  describe('search method', () => {
    beforeEach(() => {
      component.form.patchValue({ productUuid: 'valid-uuid-12345' });
    });

    it('should return early if form is invalid', () => {
      component.form.patchValue({ productUuid: '' });

      component.search();

      expect(inventoryService.getInventoryByProductId).not.toHaveBeenCalled();
    });

    it('should reset state before searching', () => {
      component.result = mockInventory;
      component.notFound = true;

      inventoryService.getInventoryByProductId.and.returnValue(of(mockInventory));

      component.search();

      expect(component.result).toEqual(mockInventory);
      expect(component.notFound).toBeFalse();
    });

    it('should set loading state during search', () => {
      inventoryService.getInventoryByProductId.and.returnValue(of(mockInventory));

      component.search();

      expect(component.loading).toBeFalse(); // Should be false after observable completes
    });

    it('should handle successful search', () => {
      inventoryService.getInventoryByProductId.and.returnValue(of(mockInventory));

      component.search();

      expect(inventoryService.getInventoryByProductId).toHaveBeenCalledWith('valid-uuid-12345');
      expect(component.result).toEqual(mockInventory);
      expect(component.loading).toBeFalse();
      expect(component.notFound).toBeFalse();
    });

    it('should handle search error', () => {
      inventoryService.getInventoryByProductId.and.returnValue(throwError(() => new Error('Not found')));

      component.search();

      expect(component.result).toBeNull();
      expect(component.notFound).toBeTruthy();
      expect(component.loading).toBeFalse();
    });

    it('should call service with correct product UUID', () => {
      const testUuid = 'test-product-uuid-123';
      component.form.patchValue({ productUuid: testUuid });
      inventoryService.getInventoryByProductId.and.returnValue(of(mockInventory));

      component.search();

      expect(inventoryService.getInventoryByProductId).toHaveBeenCalledWith(testUuid);
    });
  });

  describe('clear method', () => {
    it('should reset form and component state', () => {
      // Set up some state
      component.form.patchValue({ productUuid: 'some-uuid' });
      component.result = mockInventory;
      component.notFound = true;

      component.clear();

      expect(component.form.get('productUuid')?.value).toBeNull();
      expect(component.result).toBeNull();
      expect(component.notFound).toBeFalse();
    });

    it('should reset all form fields', () => {
      component.form.patchValue({ productUuid: 'test-uuid' });

      component.clear();

      expect(component.form.value.productUuid).toBeNull();
    });
  });

  describe('openCreateDialog', () => {
    it('should open dialog with correct data', () => {
      const testUuid = 'test-uuid-123';
      component.form.patchValue({ productUuid: testUuid });
      const mockDialogRef = { afterClosed: () => of(true) };
      dialog.open.and.returnValue(mockDialogRef as any);

      component.openCreateDialog();

      expect(dialog.open).toHaveBeenCalledWith(jasmine.any(Function), {
        width: '500px',
        data: { productUuid: testUuid }
      });
    });

    it('should search again after successful creation', () => {
      const mockDialogRef = { afterClosed: () => of(true) };
      dialog.open.and.returnValue(mockDialogRef as any);
      spyOn(component, 'search');

      component.openCreateDialog();

      expect(component.search).toHaveBeenCalled();
    });

    it('should not search if dialog was cancelled', () => {
      const mockDialogRef = { afterClosed: () => of(false) };
      dialog.open.and.returnValue(mockDialogRef as any);
      spyOn(component, 'search');

      component.openCreateDialog();

      expect(component.search).not.toHaveBeenCalled();
    });

    it('should not search if no result from dialog', () => {
      const mockDialogRef = { afterClosed: () => of(null) };
      dialog.open.and.returnValue(mockDialogRef as any);
      spyOn(component, 'search');

      component.openCreateDialog();

      expect(component.search).not.toHaveBeenCalled();
    });
  });

  describe('component state management', () => {
    it('should maintain consistent state during operations', () => {
      // Initial state
      expect(component.loading).toBeFalse();
      expect(component.notFound).toBeFalse();
      expect(component.result).toBeUndefined();

      // During search
      component.form.patchValue({ productUuid: '12345' });
      inventoryService.getInventoryByProductId.and.returnValue(of(mockInventory));

      component.search();

      // After successful search
      expect(component.result).toEqual(mockInventory);
      expect(component.loading).toBeFalse();
      expect(component.notFound).toBeFalse();
    });

    it('should handle multiple search operations correctly', () => {
      component.form.patchValue({ productUuid: '12345' });

      // First search - success
      inventoryService.getInventoryByProductId.and.returnValue(of(mockInventory));
      component.search();
      expect(component.result).toEqual(mockInventory);

      // Second search - error
      inventoryService.getInventoryByProductId.and.returnValue(throwError(() => new Error('Not found')));
      component.search();
      expect(component.result).toBeNull();
      expect(component.notFound).toBeTruthy();
    });
  });
});
