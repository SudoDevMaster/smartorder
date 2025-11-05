import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { HttpClient, HttpRequest } from '@angular/common/http';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { ApiSecretInterceptor } from './api-secret.interceptor';
import { environment } from 'src/app/enviroment/enviroment';

describe('ApiSecretInterceptor', () => {
  let httpClient: HttpClient;
  let httpTestingController: HttpTestingController;
  let interceptor: ApiSecretInterceptor;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        ApiSecretInterceptor,
        {
          provide: HTTP_INTERCEPTORS,
          useClass: ApiSecretInterceptor,
          multi: true
        }
      ]
    });

    httpClient = TestBed.inject(HttpClient);
    httpTestingController = TestBed.inject(HttpTestingController);
    interceptor = TestBed.inject(ApiSecretInterceptor);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('should be created', () => {
    expect(interceptor).toBeTruthy();
  });

  it('should add X-API-SECRET header to requests', () => {
    const testUrl = '/api/test';
    const testData = { test: 'data' };

    httpClient.post(testUrl, testData).subscribe();

    const req = httpTestingController.expectOne(testUrl);
    expect(req.request.headers.has('X-API-SECRET')).toBeTruthy();
    expect(req.request.headers.get('X-API-SECRET')).toBe(environment.apiSecretKey);

    req.flush({});
  });

  it('should preserve existing headers while adding X-API-SECRET', () => {
    const testUrl = '/api/test';
    const testData = { test: 'data' };
    const customHeaders = { 'Content-Type': 'application/json', 'Authorization': 'Bearer token' };

    httpClient.post(testUrl, testData, { headers: customHeaders }).subscribe();

    const req = httpTestingController.expectOne(testUrl);
    expect(req.request.headers.get('X-API-SECRET')).toBe(environment.apiSecretKey);
    expect(req.request.headers.get('Content-Type')).toBe('application/json');
    expect(req.request.headers.get('Authorization')).toBe('Bearer token');

    req.flush({});
  });

  it('should work with GET requests', () => {
    const testUrl = '/api/products';

    httpClient.get(testUrl).subscribe();

    const req = httpTestingController.expectOne(testUrl);
    expect(req.request.headers.has('X-API-SECRET')).toBeTruthy();
    expect(req.request.headers.get('X-API-SECRET')).toBe(environment.apiSecretKey);

    req.flush([]);
  });

  it('should work with PUT requests', () => {
    const testUrl = '/api/products/123';
    const testData = { name: 'Updated Product' };

    httpClient.put(testUrl, testData).subscribe();

    const req = httpTestingController.expectOne(testUrl);
    expect(req.request.headers.has('X-API-SECRET')).toBeTruthy();
    expect(req.request.headers.get('X-API-SECRET')).toBe(environment.apiSecretKey);

    req.flush({});
  });

  it('should work with DELETE requests', () => {
    const testUrl = '/api/products/123';

    httpClient.delete(testUrl).subscribe();

    const req = httpTestingController.expectOne(testUrl);
    expect(req.request.headers.has('X-API-SECRET')).toBeTruthy();
    expect(req.request.headers.get('X-API-SECRET')).toBe(environment.apiSecretKey);

    req.flush({});
  });
});
