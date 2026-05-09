import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize, switchMap } from 'rxjs';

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

  clearCartLocal() {
    const current = this.cart();

    if (!current || !current.items || current.items.length === 0) {
      this.cart.set({ items: [], totalQuantity: 0 });
      return;
    }

    this.error.set(null);
    this.isLoading.set(true);

    const deleteCalls = current.items.flatMap(item =>
      Array(item.quantity).fill(item.movieId)
    );

    let request$ = this.cartService.deleteItem(deleteCalls[0]);

    for (let i = 1; i < deleteCalls.length; i++) {
      request$ = request$.pipe(
        switchMap(() => this.cartService.deleteItem(deleteCalls[i]))
      );
    }

    request$
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: () => {
          this.cart.set({
            items: [],
            totalQuantity: 0
          });
        },
        error: (err) => {
          this.error.set(err?.message ?? 'Clear cart failed');
        }
      });
  }
}