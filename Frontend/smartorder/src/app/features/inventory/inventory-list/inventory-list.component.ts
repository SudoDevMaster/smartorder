import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { MatDialog } from '@angular/material/dialog';

import { InventoryFormComponent } from '../inventory-form/inventory-form.component';
import { InventoryResponseDTO } from 'src/app/core/model/inventory-response.model';
import { InventoryService } from 'src/app/core/service/inventory.service';

import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';


@Component({
  selector: 'app-inventory-list',
  templateUrl: './inventory-list.component.html',
  styleUrls: ['./inventory-list.component.scss']
})
export class InventoryListComponent {
  result?: InventoryResponseDTO | null;
  loading = false;
  notFound = false;

  form = this.fb.group({
    productUuid: ['', [Validators.required, Validators.minLength(5)]],
  });

  constructor(
    private fb: FormBuilder,
    private service: InventoryService,
    private dialog: MatDialog
  ) {}

  search() {
    this.result = null;
    this.notFound = false;
    if (this.form.invalid) return;

    this.loading = true;
    const productUuid = this.form.value.productUuid!;

    this.service.getInventoryByProductId(productUuid).subscribe({
      next: (res) => {
        this.result = res;
        this.loading = false;
      },
      error: () => {
        this.result = null;
        this.notFound = true;
        this.loading = false;
      },
    });
  }

  clear() {
    this.form.reset();
    this.result = null;
    this.notFound = false;
  }

  openCreateDialog() {
   this.dialog.open(InventoryFormComponent, {
      width: '500px',
      data: { productUuid: this.form.value.productUuid }
    }).afterClosed().subscribe((created) => {
      if (created) {
        this.search();
      }
    });
  }
}
