import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { ProductResponseDTO } from 'src/app/core/model/product-response.model';

@Component({
  selector: 'app-product-buy',
  templateUrl: './product-buy.component.html',
  styleUrls: ['./product-buy.component.scss']
})
export class ProductBuyComponent {
   quantity: number = 1;

  constructor(
    private dialogRef: MatDialogRef<ProductBuyComponent>,
    @Inject(MAT_DIALOG_DATA) public data: ProductResponseDTO
  ) {}

  cancel() {
    this.dialogRef.close();
  }

  buy() {
    this.dialogRef.close(this.quantity);
  }
}
