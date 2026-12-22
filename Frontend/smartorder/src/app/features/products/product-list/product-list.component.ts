import { Component, OnInit } from '@angular/core';
import { MatTableDataSource } from '@angular/material/table';
import { MatDialog } from '@angular/material/dialog';
import { filter, switchMap } from 'rxjs';
import { ProductsService } from 'src/app/core/service/product.service';
import { ProductResponseDTO } from 'src/app/core/model/product-response.model';
import { ProductFormComponent } from '../product-form/product-form.component';
import { ProductBuyComponent } from '../product-buy/product-buy.component';
import { InventoryService } from 'src/app/core/service/inventory.service';

@Component({
  selector: 'app-product-list',
  templateUrl: './product-list.component.html',
})
export class ProductListComponent implements OnInit {
  displayedColumns: string[] = ['name', 'category', 'price', 'quantity', 'actions'];
  dataSource = new MatTableDataSource<ProductResponseDTO>([]);
  allProducts: ProductResponseDTO[] = [];
  searchId: string = '';

  constructor(private productService: ProductsService, private dialog: MatDialog, private inventoryService : InventoryService) {}

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts() {
    this.productService.getAll().subscribe((res) => {
      this.dataSource.data = res.content;
      this.allProducts = this.dataSource.data;

    });
  }

  editProduct(product?: ProductResponseDTO) {
    this.dialog.open(ProductFormComponent, {
      width: '500px',
      data: product
    }).afterClosed().subscribe(() => this.loadProducts());
  }

  deleteProduct(uuid: string) {
    this.productService.deleteProduct(uuid).subscribe(() => this.loadProducts());
  }

    searchById() {
    if (!this.searchId) return;

    const found = this.allProducts.find(p => p.uuid === this.searchId);
    if (found) {
      this.dataSource.data = [found]; // reemplaza la tabla con el producto encontrado
    } else {
      this.dataSource.data = []; // ningún resultado
    }
  }

  resetSearch() {
    this.searchId = '';
    this.dataSource.data = this.allProducts;
  }


  openBuyDialog(product: ProductResponseDTO) {
    // Las existencias reales están en inventario; las reservadas no se venden
    this.inventoryService.getInventoryByProductId(product.uuid).pipe(
      switchMap(inventory => this.dialog.open(ProductBuyComponent, {
        width: '400px',
        data: { ...product, quantity: inventory.quantity - inventory.reservedQuantity }
      }).afterClosed()),
      filter(quantity => !!quantity),
      switchMap(quantity => this.inventoryService.updateQuantity(product.uuid, quantity))
    ).subscribe(() => this.loadProducts());
  }


}
