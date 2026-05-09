import { TestBed } from '@angular/core/testing';

import {
  HttpClientTestingModule,
  HttpTestingController
} from '@angular/common/http/testing';

import { StarService } from './StarService';

import { environment } from '../../../environment/environment';

import { StarDto } from '../models/StarDto';
import { MovieDto } from '../models/MovieDto';

describe('StarService (HTTP Mock Tests)', () => {

  let service: StarService;
  let httpMock: HttpTestingController;

  beforeEach(() => {

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [StarService],
    });

    service = TestBed.inject(StarService);
    httpMock = TestBed.inject(HttpTestingController);

  });

  // Ensures no unexpected HTTP requests remain after each test
  afterEach(() => httpMock.verify());

  // ============================================================
  // GET STAR DETAILS
  // ============================================================

  it('should fetch star details by id', () => {

    const mockStar: StarDto = {
      id: 'nm1313404',
      name: 'Christopher Penney',
      birthYear: 1982,
    };

    service.getStar(mockStar.id).subscribe(response => {

      // Ensure response is mapped correctly
      expect(response.id).toBe('nm1313404');

      expect(response.name).toBe('Christopher Penney');

      expect(response.birthYear).toBe(1982);

    });

    const req = httpMock.expectOne(
      `${environment.backendUrl}/api/stars/${mockStar.id}`
    );

    // Ensure correct HTTP method is used
    expect(req.request.method).toBe('GET');

    // Ensure session credentials/cookies are included
    expect(req.request.withCredentials).toBeTruthy();

    req.flush(mockStar);

  });

  // ============================================================
  // GET MOVIES OF STAR
  // ============================================================

  it('should fetch movies of a star', () => {

    const starId = 'nm1636964';

    const mockMovies: MovieDto[] = [
      {
        id: 'tt0413051',
        title: 'No Longer My Twin',
        year: 2002,
        director: 'Robert G. Christie',
        rating: 1.4,

        genres: [
          {
            id: 16,
            name: 'Mystery'
          }
        ],

        stars: [
          {
            id: 'nm1636964',
            name: 'Phantom Artsy',
            birthYear: 1980,
          },
          {
            id: 'nm1382753',
            name: 'Maria Angelucci',
            birthYear: 1975,
          },
        ],
      },
    ];

    service.getMoviesOfStar(starId).subscribe(response => {

      // Ensure movies are returned correctly
      expect(response.length).toBe(1);

      const movie = response[0];

      expect(movie.title).toBe('No Longer My Twin');

      expect(movie.director).toBe('Robert G. Christie');

      // Ensure nested arrays are mapped correctly
      expect(movie.genres[0].name).toBe('Mystery');

      expect(movie.stars[0].name).toBe('Phantom Artsy');

    });

    const req = httpMock.expectOne(
      `${environment.backendUrl}/api/stars/${starId}/movies`
    );

    // Ensure correct HTTP method is used
    expect(req.request.method).toBe('GET');

    // Ensure session credentials/cookies are included
    expect(req.request.withCredentials).toBeTruthy();

    req.flush(mockMovies);

  });

});