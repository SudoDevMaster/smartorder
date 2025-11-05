import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ProductResponseDTO } from 'src/app/core/model/product-response.model';
import { ProductsService } from 'src/app/core/service/product.service';

@Component({
  selector: 'app-product-detail',
  templateUrl: './product-detail.component.html'
})
export class ProductDetailComponent implements OnInit {
  product?: ProductResponseDTO;

  constructor(private route: ActivatedRoute, private productService: ProductsService) {}

  ngOnInit(): void {
    const uuid = this.route.snapshot.paramMap.get('uuid')!;
    this.productService.getById(uuid).subscribe(res => (this.product = res));
  }
}
