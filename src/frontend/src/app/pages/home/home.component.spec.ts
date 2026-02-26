import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HomeComponent } from './home.component';
import { Router } from '@angular/router';
import { By } from '@angular/platform-browser';

describe('HomeComponent (Home Navigation)', () => {
  let component: HomeComponent;
  let fixture: ComponentFixture<HomeComponent>;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HomeComponent], // Standalone component
    }).compileComponents();

    fixture = TestBed.createComponent(HomeComponent);
    component = fixture.componentInstance;
    router = TestBed.inject(Router);

    fixture.detectChanges(); // triggers ngOnInit (mock mapping)
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  /* =========================
     Mock Mapping Tests
  ========================= */

  it('should load genres from mock response on init', () => {
    expect(component.genres.length).toBeGreaterThan(0);
    expect(component.genres).toContain('Comedy');
  });

  it('should load title filters (0-9, A-Z) from mock response on init', () => {
    expect(component.titleFilters.length).toBe(36);
    expect(component.titleFilters).toContain('0');
    expect(component.titleFilters).toContain('A');
    expect(component.titleFilters).toContain('Z');
  });

  it('should render genre buttons in the UI (generated from genres[])', () => {
    // Genre section buttons are the first outline-secondary buttons group after the search card
    // We'll query all buttons and ensure at least one genre exists
    const genreButtons = fixture.debugElement.queryAll(By.css('button.btn.btn-sm.btn-outline-secondary'));
    expect(genreButtons.length).toBeGreaterThan(0);

    // sanity: one of them should show "Comedy"
    const hasComedy = genreButtons.some(b => (b.nativeElement as HTMLButtonElement).textContent?.trim() === 'Comedy');
    expect(hasComedy).toBeTrue();
  });

  /* =========================
     Navigation Tests (Router)
  ========================= */

  it('goToSearchResults should navigate to /movies with only non-empty params', () => {
    const navSpy = spyOn(router, 'navigate');

    component.filters.title = 'matrix';
    component.filters.year = '';
    component.filters.director = 'nolan';
    component.filters.star = 'keanu';

    component.goToSearchResults();

    expect(navSpy).toHaveBeenCalledWith(['/movies'], {
      queryParams: {
        title: 'matrix',
        director: 'nolan',
        starName: 'keanu',
      }
    });
  });

  it('onClear should reset filters', () => {
    component.filters.title = 'x';
    component.filters.year = '1999';
    component.onClear();

    expect(component.filters).toEqual({
      title: '',
      year: '',
      director: '',
      star: ''
    });
  });

  it('goToBrowseGenre should navigate to /movies with genre param', () => {
    const navSpy = spyOn(router, 'navigate');

    component.goToBrowseGenre('Comedy');

    expect(navSpy).toHaveBeenCalledWith(['/movies'], {
      queryParams: { genre: 'Comedy' }
    });
  });

  it('goToBrowseTitle should navigate to /movies with startsWith param', () => {
    const navSpy = spyOn(router, 'navigate');

    component.goToBrowseTitle('A');

    expect(navSpy).toHaveBeenCalledWith(['/movies'], {
      queryParams: { startsWith: 'A' }
    });
  });
});