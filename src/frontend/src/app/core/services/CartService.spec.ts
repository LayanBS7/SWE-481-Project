import { TestBed } from '@angular/core/testing';
import {HttpClientTestingModule,HttpTestingController} from '@angular/common/http/testing';
import { CartService } from './CartService';
import { environment } from '../../../environment/environment';
import {CartDto, CartItemDto} from '../models/CartDto';

describe('CartService (HTTP Mock Tests)', () => {

  let service: CartService;
  let httpMock: HttpTestingController;

  beforeEach(() => {

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [CartService],
    });

    service = TestBed.inject(CartService);
    httpMock = TestBed.inject(HttpTestingController);

  });

  // Ensures no unexpected HTTP requests remain after each test
  afterEach(() => httpMock.verify());

  // ============================================================
  // GET CART
  // ============================================================

  it('should send GET request and return current cart', () => {

    const mockItem: CartItemDto = {
      movieId: 'tt123',
      title: 'Movie Title',
      quantity: 2,
    };

    const mockCart: CartDto = {
      items: [mockItem],
      totalQuantity: 2,
    };

    service.getCart().subscribe((res) => {

      // Ensure cart response is mapped correctly
      expect(res.items.length).toBe(1);

      expect(res.items[0].movieId).toBe('tt123');
      expect(res.items[0].quantity).toBe(2);

      expect(res.totalQuantity).toBe(2);

    });

    const req = httpMock.expectOne(
      `${environment.backendUrl}/api/cart`
    );

    // Ensure correct HTTP method is used
    expect(req.request.method).toBe('GET');

    req.flush(mockCart);

  });

  // ============================================================
  // ADD ITEM
  // ============================================================

  it('should send POST request and add item to cart', () => {

    const body: CartItemDto = {
      movieId: 'tt999',
      title: 'New Movie',
      quantity: 1,
    };

    const mockCart: CartDto = {
      items: [body],
      totalQuantity: 1,
    };

    service.addItem(body).subscribe((res) => {

      // Ensure updated cart response is mapped correctly
      expect(res.items.length).toBe(1);

      expect(res.items[0].movieId).toBe('tt999');

      expect(res.totalQuantity).toBe(1);

    });

    const req = httpMock.expectOne(
      `${environment.backendUrl}/api/cart/addItem`
    );

    // Ensure correct HTTP method is used
    expect(req.request.method).toBe('POST');

    // Ensure request body matches added item
    expect(req.request.body.movieId).toBe(body.movieId);
    expect(req.request.body.title).toBe(body.title);
    expect(req.request.body.quantity).toBe(body.quantity);

    req.flush(mockCart);

  });

  // ============================================================
  // UPDATE ITEM
  // ============================================================

  it('should send PATCH request and update item quantity', () => {

    const movieId = 'tt123';
    const quantity = 5;

    const mockCart: CartDto = {
      items: [{
        movieId,
        title: 'Movie Title',
        quantity
      }],
      totalQuantity: 5,
    };

    service.updateItem(movieId, quantity).subscribe((res) => {

      // Ensure updated quantity is reflected in response
      expect(res.items[0].movieId).toBe(movieId);

      expect(res.items[0].quantity).toBe(quantity);

      expect(res.totalQuantity).toBe(5);

    });

    const req = httpMock.expectOne(
      `${environment.backendUrl}/api/cart/updateItem/${movieId}`
    );

    // Ensure correct HTTP method is used
    expect(req.request.method).toBe('PATCH');

    // Ensure request body sends updated quantity
    expect(req.request.body.quantity).toBe(quantity);

    req.flush(mockCart);

  });

  // ============================================================
  // DELETE ITEM
  // ============================================================

  it('should send DELETE request and remove item from cart', () => {

    const movieId = 'tt123';

    const mockCart: CartDto = {
      items: [],
      totalQuantity: 0,
    };

    service.deleteItem(movieId).subscribe((res) => {

      // Ensure cart becomes empty after deletion
      expect(res.items.length).toBe(0);

      expect(res.totalQuantity).toBe(0);

    });

    const req = httpMock.expectOne(
      `${environment.backendUrl}/api/cart/deleteItem/${movieId}`
    );

    // Ensure correct HTTP method is used
    expect(req.request.method).toBe('DELETE');

    req.flush(mockCart);

  });

});