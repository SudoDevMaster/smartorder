import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { InventoryService } from 'src/app/core/service/inventory.service';
@Component({
  selector: 'app-inventory-form',
  templateUrl: './inventory-form.component.html'
})
export class InventoryFormComponent {
  form = this.fb.group({
    productUuid: ['', Validators.required],
    category: ['', Validators.required],
    quantity: [0, Validators.required],
    reservedQuantity: [0, Validators.required],
    wareHouseLocation: ['', Validators.required],
  });

  constructor(
    private fb: FormBuilder,
    private inventoryService: InventoryService,
    private router: Router,
    private snack: MatSnackBar
  ) {}

  onSubmit(): void {
    if (this.form.valid) {
      this.inventoryService.createInventoryRecord(this.form.value).subscribe(() => {
        this.snack.open('Inventario creado', 'Cerrar', { duration: 2000 });
        this.router.navigate(['/inventory']);
      });
    }
  }
}
