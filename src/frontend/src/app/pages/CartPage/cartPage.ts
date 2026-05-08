import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize } from 'rxjs';

import { CartService } from '../../core/services/CartService';
import { CartDto } from '../../core/models/CartDto';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-cart-page',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './cartPage.html',
  styleUrls: ['./cartPage.css'],
})
export class CartPageComponent {
  cart = signal<CartDto | null>(null);
  isLoading = signal<boolean>(false);
  error = signal<string | null>(null);

  // demo inputs (used when we update/delete via table inputs)
  movieId = signal<string>('');
  title = signal<string>('');
  quantity = signal<number>(1);

  constructor(private cartService: CartService) {}

  setMovieId(v: string) { this.movieId.set(v); }
  setTitle(v: string) { this.title.set(v); }
  setQuantity(v: number) { this.quantity.set(v); }

  ngOnInit(): void {
    this.loadCart();
  } 


  loadCart() {
    this.error.set(null);
    this.isLoading.set(true);

    this.cartService.getCart()
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (res) => this.cart.set(res),
        error: (err) => this.error.set(err?.message ?? 'Cart GET failed'),
      });
  }

  addItem() {
    this.error.set(null);
    this.isLoading.set(true);

    this.cartService.addItem({
      movieId: this.movieId(),
      title: this.title(),
      quantity: this.quantity(),
    })
    .pipe(finalize(() => this.isLoading.set(false)))
    .subscribe({
      next: (res) => this.cart.set(res),
      error: (err) => this.error.set(err?.message ?? 'Cart ADD failed'),
    });
  }

  updateItemById(movieId: string, qty: number) {
    this.error.set(null);
    this.isLoading.set(true);

    this.cartService.updateItem(movieId, qty)
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (res) => this.cart.set(res),
        error: (err) => this.error.set(err?.message ?? 'Cart UPDATE failed'),
      });
  }

  deleteItemById(movieId: string) {
    this.error.set(null);
    this.isLoading.set(true);

    this.cartService.deleteItem(movieId)
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (res) => this.cart.set(res),
        error: (err) => this.error.set(err?.message ?? 'Cart DELETE failed'),
      });
  }

  async clearCartLocal() {
    const current = this.cart();
    if (!current) return;

    // Wait for ALL deletes to complete before updating local state
    const deletePromises = current.items.map(item =>
        this.cartService.deleteItem(item.movieId).toPromise()
    );
    
    await Promise.all(deletePromises);

    this.cart.set({
        ...current,
        items: [],
        totalQuantity: 0,
    } as any);

  }
}