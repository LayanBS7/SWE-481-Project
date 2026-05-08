import { TestBed } from '@angular/core/testing';
import {HttpClientTestingModule,HttpTestingController} from '@angular/common/http/testing';
import { CheckoutService } from './CheckoutService';
import { environment } from '../../../environment/environment';
import { CheckoutDto } from '../models/CheckoutDto';

describe('CheckoutService (HTTP Mock Tests)', () => {

  let service: CheckoutService;
  let httpMock: HttpTestingController;

  beforeEach(() => {

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [CheckoutService],
    });

    service = TestBed.inject(CheckoutService);
    httpMock = TestBed.inject(HttpTestingController);

  });

  // Ensures no unexpected HTTP requests remain after each test
  afterEach(() => httpMock.verify());

  // ============================================================
  // CHECKOUT
  // ============================================================

  it('should send POST request and return checkout response', () => {

    const body = {
      firstName: 'lulu',
      lastName: 'hamad',
      cardNumber: '1234567890123456',
      expiration: '12/2026',
    };

    const mockRes: CheckoutDto = {
      success: true,
      message: 'Transaction succeeded (mock)',
    };

    service.checkout(body).subscribe((res) => {

      // Ensure checkout response is mapped correctly
      expect(res.success).toBe(true);

      expect(res.message).toContain('Transaction');

    });

    const req = httpMock.expectOne(
      `${environment.backendUrl}/api/checkout`
    );

    // Ensure correct HTTP method is used
    expect(req.request.method).toBe('POST');

    // Ensure request body matches checkout input
    expect(req.request.body.firstName).toBe(body.firstName);
    expect(req.request.body.lastName).toBe(body.lastName);

    expect(req.request.body.cardNumber).toBe(body.cardNumber);
    expect(req.request.body.expiration).toBe(body.expiration);

    req.flush(mockRes);

  });

});