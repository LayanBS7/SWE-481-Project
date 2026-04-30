## Caching

Caching is a performance optimization technique that stores the results of expensive operations so that future requests for the same data can be served faster without repeating the work. In this project, caching was implemented on both the frontend (Angular) and backend (Spring Boot) to reduce unnecessary database queries and backend requests.

---

### Backend Caching (Spring Boot)

The backend cache is shared across **all users connected to the same server**. When any user makes a request, the result is stored on the server. If another user makes the identical request, the server returns the cached result instantly without hitting the database, meaning the database is only queried once for that particular request regardless of how many users ask for it.

Spring Boot's `@Cacheable` annotation was used to implement this. For example, caching movies by genre:

```java
@Cacheable(value = "moviesByGenre", key = "{#genreId, #page, #pageSize}")
public MoviesPageState browseMoviesByGenre(Integer genreId, int page, int pageSize) {
    // hits the database only when result is not already cached
}
```

This was applied to all movie, genre, and star related read operations throughout the backend services. To enable caching, `@EnableCaching` was added to `BackendApplication.java`.

---

### Frontend Caching (Angular)

The frontend cache prevents unnecessary backend requests. It lives inside Angular services as in-memory `Map` objects and persists as the user navigates between pages within the same session. However, it starts fresh every time the user opens a new tab, refreshes the page, or closes the browser.

The most impactful example is **genre caching**. Genres are displayed on the home page, and without caching, every time the user navigates back to the home page a new request would be sent to the backend to fetch the same genre list. With caching, genres are fetched only once per session and reused on every subsequent visit:

```typescript
getAllGenres(): Observable<GenreDto[]> {
  if (this.cachedGenres) {
    return of(this.cachedGenres); // return cached, no HTTP call
  }
  return this.http.get<GenreDto[]>(this.apiUrl).pipe(
    tap(genres => this.cachedGenres = genres) // store on first fetch
  );
}
```

The same caching pattern was also applied to movie search results, browsing by genre, browsing by first letter, movie details, and star details to further enhance overall application performance and reduce redundant backend calls.

---

Together, the two caching layers work as follows:

```
User request → Frontend cache (instant, prevents backend request)
                      ↓ not in frontend cache
             → Backend cache (fast, prevents database query, shared across all users)
                      ↓ not in backend cache
             → Database (queried only when necessary)
```

---
However, after further research and reflection on the course material, it was found that the delay introduced by a backend request is generally very small compared to the cost of a database query. The real performance gain comes from the backend cache, not the frontend cache. 
In the case of genres, frontend caching makes clear sense since genres are always present on the home page and never change avoiding a repeated request on every home page visit is a genuine improvement. 
For other data such as movie search results or star details, the frontend cache consumes browser memory without providing a significant performance benefit, since the backend cache already handles the heavy lifting. The frontend caching for those cases was kept for learning, to understand and practice the difference between the two caching layers.