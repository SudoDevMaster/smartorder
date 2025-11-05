import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { FormsModule } from '@angular/forms';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';

import { ProductBuyComponent } from './product-buy.component';
import { ProductResponseDTO } from 'src/app/core/model/product-response.model';

describe('ProductBuyComponent', () => {
  let component: ProductBuyComponent;
  let fixture: ComponentFixture<ProductBuyComponent>;
  let dialogRef: jasmine.SpyObj<MatDialogRef<ProductBuyComponent>>;

  const mockProduct: ProductResponseDTO = {
    uuid: '123',
    name: 'Test Product',
    description: 'Test Description',
    category: 'Electronics',
    price: 99.99,
    quantity: 10,
    createdAt: '2023-01-01T00:00:00Z',
    attributes: {}
  };

  beforeEach(async () => {
    const dialogRefSpy = jasmine.createSpyObj('MatDialogRef', ['close']);

    await TestBed.configureTestingModule({
      declarations: [ProductBuyComponent],
      imports: [
        MatDialogModule,
        MatButtonModule,
        MatInputModule,
        MatFormFieldModule,
        FormsModule,
        NoopAnimationsModule
      ],
      providers: [
        { provide: MatDialogRef, useValue: dialogRefSpy },
        { provide: MAT_DIALOG_DATA, useValue: mockProduct }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ProductBuyComponent);
    component = fixture.componentInstance;
    dialogRef = TestBed.inject(MatDialogRef) as jasmine.SpyObj<MatDialogRef<ProductBuyComponent>>;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize with default quantity', () => {
    expect(component.quantity).toBe(1);
  });

  it('should initialize with provided product data', () => {
    expect(component.data).toEqual(mockProduct);
  });

  it('should close dialog without data when cancel is called', () => {
    component.cancel();
    expect(dialogRef.close).toHaveBeenCalledWith();
  });

  it('should close dialog with quantity when buy is called', () => {
    component.quantity = 5;
    component.buy();
    expect(dialogRef.close).toHaveBeenCalledWith(5);
  });

  it('should handle different quantity values', () => {
    component.quantity = 10;
    component.buy();
    expect(dialogRef.close).toHaveBeenCalledWith(10);
  });
});
