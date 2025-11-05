import { Injectable } from '@angular/core';
import {
  HttpInterceptor,
  HttpRequest,
  HttpHandler,
  HttpEvent,
} from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/app/enviroment/enviroment';

@Injectable()
export class ApiSecretInterceptor implements HttpInterceptor {

  // 🔐 Define aquí tu valor del API SECRET de momento
  private readonly API_SECRET = environment.apiSecretKey;

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const cloned = req.clone({
      setHeaders: {
        'X-API-SECRET': this.API_SECRET
      }
    });
    return next.handle(cloned);
  }
}
