import { Component, Inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, FormArray } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { switchMap } from 'rxjs';
import { InventoryRequestDTO } from 'src/app/core/model/inventory-request.model';
import { ProductRequestDTO } from 'src/app/core/model/product-request.model';
import { InventoryService } from 'src/app/core/service/inventory.service';
import { ProductsService } from 'src/app/core/service/product.service';


@Component({
  selector: 'app-product-form',
  templateUrl: './product-form.component.html'
})
export class ProductFormComponent implements OnInit {
  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private dialogRef: MatDialogRef<ProductFormComponent>,
    private productService: ProductsService,
    @Inject(MAT_DIALOG_DATA) public data: any,
    private inventoryService: InventoryService
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      uuid: [this.data?.uuid || null],
      name: [this.data?.name || '', Validators.required],
      description: [this.data?.description || '', Validators.required],
      category: [this.data?.category || '', Validators.required],
      price: [this.data?.price || null, [Validators.required, Validators.min(0.1)]],
      quantity: [this.data?.quantity || 1, [Validators.required, Validators.min(1)]],
      attributes: this.fb.array([])
    });

    if (this.data?.attributes) {
      Object.entries(this.data.attributes).forEach(([key, value]) => this.addAttribute(key, value as string));
    } else {
      this.addAttribute();
    }
  }

  get attributes(): FormArray {
    return this.form.get('attributes') as FormArray;
  }

  addAttribute(key: string = '', value: string = '') {
    this.attributes.push(this.fb.group({ key: [key], value: [value] }));
  }

  removeAttribute(index: number) {
    this.attributes.removeAt(index);
  }

  save() {
    const dto: ProductRequestDTO = {
      ...this.form.value,
      attributes: Object.fromEntries(this.attributes.value.map((a: any) => [a.key, a.value]))
    };

    if (dto.uuid) {
      // Actualizar producto existente
      this.productService.updateProduct(dto).subscribe(() => this.dialogRef.close());
    } else {
      // Crear nuevo producto y luego crear su inventario para poder sincronizar
      this.productService.createProduct(dto).pipe(
        switchMap((createdProduct: any) => {
          const inventoryData: InventoryRequestDTO = {
            productUuid: createdProduct.uuid,
            category: dto.category,
            quantity: dto.quantity,
            reservedQuantity: 2,
            wareHouseLocation: 'ALMACEN_PRINCIPAL'
          };
          return this.inventoryService.createInventoryRecord(inventoryData);
        })
      ).subscribe(() => this.dialogRef.close());
    }
  }
}
