import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {environment} from '../../../environment/environment';

export interface CheckoutRequest {
  firstName: string;
  lastName: string;
  cardNumber: string;
  expiration: string;
}

export interface CheckoutResponse {
  success: boolean;
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class CheckoutService {
  private baseUrl = environment.backendUrl;

  constructor(private http: HttpClient) {}

  checkout(data: CheckoutRequest): Observable<CheckoutResponse> {
    return this.http.post<CheckoutResponse>((`${this.baseUrl}/api/checkout`), data, {
      withCredentials: true
    });
  }
}