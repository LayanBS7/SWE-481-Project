/* =========================
   Angular Core Imports
========================= */
import { Component, OnInit } from '@angular/core';

/* =========================
   Angular Modules
   - CommonModule: *ngFor, *ngIf
   - FormsModule: [(ngModel)]
   - RouterModule: routerLink
========================= */
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';

/* =========================
   Custom Type: TitleFilter
   (A–Z or 0–9) used for browsing by first character
========================= */
type TitleFilter = string;

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css'],
})
export class HomeComponent implements OnInit {

  /* =========================
     Constructor: Router Injection
     We only navigate from Home → /movies
  ========================= */
  constructor(private router: Router) {}

  /* =========================
     UI Model: Search Filters
     Stored locally in Home page only
  ========================= */
  filters = {
    title: '',
    year: '',
    director: '',
    star: ''
  };

  /* =========================
     Data shown in UI
     IMPORTANT: Not hard-coded directly.
     They will be loaded from mock response below.
  ========================= */
  genres: string[] = [];
  titleFilters: TitleFilter[] = [];

  /* =========================
     Mock Response (Simulated API/DB)
     This represents what we expect to receive later
     from backend/service (Phase 4 integration).
  ========================= */
  private readonly mockHomeResponse: {
    genres: string[];
    titleFilters: TitleFilter[];
  } = {
    genres: [
      'Action','Adult','Adventure','Animation','Biography','Comedy','Crime',
      'Documentary','Drama','Family','Fantasy','History','Horror',
      'Music','Musical','Mystery','Reality-TV','Romance','Sci-Fi','Sport',
      'Thriller','War','Western'
    ],
    titleFilters: [
      // 0–9
      ...Array.from({ length: 10 }, (_, i) => String(i)),
      // A–Z
      ...Array.from({ length: 26 }, (_, i) => String.fromCharCode(65 + i)),
    ]
  };

  /* =========================
     Lifecycle: ngOnInit
     "Maps" mock response into UI variables
  ========================= */
  ngOnInit(): void {
    this.genres = [...this.mockHomeResponse.genres];
    this.titleFilters = [...this.mockHomeResponse.titleFilters];
  }

  /* =========================
     🔎 Search Navigation
     Builds query params from filled fields only
     Then navigates to /movies
  ========================= */
  goToSearchResults(): void {
    const queryParams: Record<string, string> = {};

    const title = this.filters.title.trim();
    const year = this.filters.year.trim();
    const director = this.filters.director.trim();
    const star = this.filters.star.trim();

    if (title) queryParams['title'] = title;
    if (year) queryParams['year'] = year;
    if (director) queryParams['director'] = director;

    // IMPORTANT: use starName (matches backend parameter)
    if (star) queryParams['starName'] = star;

    this.router.navigate(['/movies'], { queryParams });
  }

  /* =========================
     🧹 Clear Filters (UI Only)
  ========================= */
  onClear(): void {
    this.filters = { title: '', year: '', director: '', star: '' };
  }

  /* =========================
     🎭 Browse by Genre
     Navigates to /movies?genre=<GenreName>
  ========================= */
  goToBrowseGenre(genreName: string): void {
    this.router.navigate(['/movies'], { queryParams: { genre: genreName } });
  }

  /* =========================
     🔠 Browse by Title
     Navigates to /movies?startsWith=<A|B|0...>
  ========================= */
  goToBrowseTitle(startsWith: TitleFilter): void {
    this.router.navigate(['/movies'], { queryParams: { startsWith } });
  }
}