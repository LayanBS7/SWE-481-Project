import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {environment} from '../../../environment/environment';

export interface CartItem {
  movieId: string;
  title: string;
  quantity: number;
}

export interface Cart {
  items: CartItem[];
  totalQuantity: number;
}

@Injectable({
  providedIn: 'root'
})
export class CartService {

  private baseUrl = environment.backendUrl + '/api/cart';

  constructor(private http: HttpClient) {}

  getCart(): Observable<Cart> {
    return this.http.get<Cart>(this.baseUrl, {
      withCredentials: true
    });
  }

  addItem(item: CartItem): Observable<Cart> {
    return this.http.post<Cart>(`${this.baseUrl}/addItem`, item, {
      withCredentials: true
    });
  }

  updateItem(movieId: string, quantity: number): Observable<Cart> {
    return this.http.patch<Cart>(`${this.baseUrl}/updateItem/${movieId}`, {
      quantity: quantity
    }, {
      withCredentials: true
    });
  }

  deleteItem(movieId: string): Observable<Cart> {
    return this.http.delete<Cart>(`${this.baseUrl}/deleteItem/${movieId}`, {
      withCredentials: true
    });
  }
}