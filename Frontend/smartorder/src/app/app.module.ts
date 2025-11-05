import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

// ✅ Importa tus módulos de features
import { InventoryModule } from './features/inventory/inventory.module';
import { ProductModule } from './features/products/products.module';

// ✅ Interceptor para X-API-SECRET
import { ApiSecretInterceptor } from './core/interceptors/api-secret.interceptor';


@NgModule({
  declarations: [AppComponent],
  imports: [
    BrowserModule,
    BrowserAnimationsModule,
    HttpClientModule,
    AppRoutingModule,
    MatToolbarModule,
    MatIconModule,
    ProductModule,
    InventoryModule
  ],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: ApiSecretInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule {}
