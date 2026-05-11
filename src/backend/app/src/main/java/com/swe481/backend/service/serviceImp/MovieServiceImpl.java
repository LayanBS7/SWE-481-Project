package com.swe481.backend.service.serviceImp;

import java.util.ArrayList;
import java.util.List;

import org.jooq.Condition;

import org.jooq.Record5;
import org.jooq.impl.DSL;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import static com.jooq.swe481.generated.tables.Movies.MOVIES;
import static com.jooq.swe481.generated.tables.Stars.STARS;
import static com.jooq.swe481.generated.tables.StarsInMovies.STARS_IN_MOVIES;
import com.swe481.backend.Dto.Movie;
import com.swe481.backend.Dto.MovieSuggestion;
import com.swe481.backend.Dto.MoviesPageState;
import com.swe481.backend.Dto.Repo.MovieRepository;
import com.swe481.backend.service.serviceInterface.MovieService;

@Service
public class MovieServiceImpl implements MovieService {

	private final MovieRepository movieRepository;

	public MovieServiceImpl(MovieRepository movieRepository) {

		this.movieRepository = movieRepository;
	}

    /**
     * Search movies with optional filters and pagination.
     *
     * Logic:
     * - Receives: title, year, director, starName (all optional), page, pageSize
     *
     * 1) Validate page and pageSize — throws IllegalArgumentException if invalid
     * 2) Normalize filters (trim whitespace, treat blank as null)
     * 3) Build SQL condition from non-null filters
     * 4) Count total matching movies — return empty page if none found
     * 5) Fetch matching movie IDs for the requested page
     * 6) Fetch full movie rows for those IDs
     * 7) For each movie, fetch its genres and stars
     * 8) Return paged result
     *
     * @param title     "Melinda"   (optional)
     * @param year      2004        (optional)
     * @param director  "Woody Allen" (optional)
     * @param starName  "Will Ferrell" (optional)
     * @param page      1
     * @param pageSize  20
     *
     * @return {
     *         "page": 1,
     *         "pageSize": 20,
     *         "totalResults": 1,
     *         "totalPages": 1,
     *         "hasPrev": false,
     *         "hasNext": false,
     *         "movies": [
     *           {
     *             "id": "tt0378947",
     *             "title": "Melinda and Melinda",
     *             "year": 2004,
     *             "director": "Woody Allen",
     *             "rating": 6.5,
     *             "genres": [ { "id": 9, "name": "Drama" } ],
     *             "stars":  [ { "id": "nm0000095", "name": "Woody Allen", "birthYear": 1935 } ]
     *           }
     *         ]
     *         }
     */
	@Override
	@Cacheable(value = "movieSearch", key = "{#title, #year, #director, #starName, #page, #pageSize}")
	public MoviesPageState searchMovies(String title, Integer year, String director, String starName, int page,
			int pageSize) {
		System.out.println("[CACHE MISS] searchMovies - title: " + title + " year: " + year + " page: " + page);

		validatePaging(page, pageSize);

		String normalizedTitle = normalize(title);
		String normalizedDirector = normalize(director);
		String normalizedStarName = normalize(starName);

		Condition condition = DSL.trueCondition();

		if (normalizedTitle != null) {
			condition = condition.and(MOVIES.TITLE.containsIgnoreCase(normalizedTitle));
		}

		if (year != null) {
			condition = condition.and(MOVIES.YEAR.eq(year));
		}

		if (normalizedDirector != null) {
			condition = condition.and(MOVIES.DIRECTOR.containsIgnoreCase(normalizedDirector));
		}

		if (normalizedStarName != null) {
			condition = condition.and(
					DSL.exists(
							DSL.selectOne()
									.from(STARS_IN_MOVIES)
									.join(STARS).on(STARS.ID.eq(STARS_IN_MOVIES.STARID))
									.where(STARS_IN_MOVIES.MOVIEID.eq(MOVIES.ID))
									.and(STARS.NAME.containsIgnoreCase(normalizedStarName))));
		}	

		int totalResults = movieRepository.countMovies(condition);

		if (totalResults == 0) {
			return new MoviesPageState(page, pageSize, 0, List.of());
		}

		List<String> movieIds = movieRepository.findMovieIds(condition, page, pageSize);

		if (movieIds.isEmpty()) {
			return new MoviesPageState(page, pageSize, totalResults, List.of());
		}

		List<Record5<String, String, Integer, String, Double>> rows = movieRepository.findMovieRows(movieIds);

		List<Movie> movies = new ArrayList<>();

		for (String movieId : movieIds) {
			Record5<String, String, Integer, String, Double> row = rows.stream()
					.filter(r -> movieId.equals(r.get(0, String.class)))
					.findFirst()
					.orElse(null);

			if (row != null) {
				movies.add(new Movie(
						row.get(0, String.class),
						row.get(1, String.class),
						row.get(2, Integer.class),
						row.get(3, String.class),
						row.get(4, Double.class),
						movieRepository.findGenresByMovieId(movieId),
						movieRepository.findStarsByMovieId(movieId)));
			}
		}

		return new MoviesPageState(page, pageSize, totalResults, movies);
	}

	/**
     * Autocomplete movie titles by query prefix.
     *
     * Logic:
     * - Receives: query (String)
     *
     * 1) Normalize query (trim whitespace, treat blank as null)
     * 2) Return empty list if query is null or shorter than 3 characters
     * 3) Fetch up to 10 title suggestions matching the query
     * 4) Return list of suggestions
     *
     * @param query "mel"
     *
     * @return [
     *         { "id": "tt0332260", "title": "Camel(s)" },
     *         { "id": "tt0484383", "title": "Catching the Chameleon" }
     *         ]
     */
	@Override
	@Cacheable(value = "movieTitleSuggestions", key = "#query?.trim()?.toLowerCase()")
	public List<MovieSuggestion> autocompleteTitles(String query) {
		String normalizedQuery = normalize(query);

		if (normalizedQuery == null || normalizedQuery.length() < 3) {
			return List.of();
		}

		return movieRepository.findTitleSuggestions(normalizedQuery, 10);
	}

	/**
     * Browse movies by genre with pagination.
     *
     * Logic:
     * - Receives: genreId, page, pageSize
     *
     * 1) Validate page and pageSize — throws IllegalArgumentException if invalid
     * 2) Count total movies belonging to this genre — return empty page if none
     * 3) Fetch movie IDs for this genre for the requested page
     * 4) Fetch full movie rows for those IDs
     * 5) For each movie, fetch its genres and stars
     * 6) Return paged result
     *
     * @param genreId  1
     * @param page     1
     * @param pageSize 20
     *
     * @return {
     *         "page": 1,
     *         "pageSize": 20,
     *         "totalResults": 2,
     *         "totalPages": 1,
     *         "hasPrev": false,
     *         "hasNext": false,
     *         "movies": [
     *           {
     *             "id": "tt0443649",
     *             "title": "10,000 BC",
     *             "year": 2008,
     *             "director": "Roland Emmerich",
     *             "rating": 0.0,
     *             "genres": [ { "id": 1, "name": "Action" } ],
     *             "stars":  []
     *           }
     *         ]
     *         }
     */
	@Override
	@Cacheable(value = "moviesByGenre", key = "{#genreId, #page, #pageSize}")
	public MoviesPageState browseMoviesByGenre(Integer genreId, int page, int pageSize) {
		System.out.println("[CACHE MISS] browseMoviesByGenre called - genreId: " + genreId + " page: " + page);
		validatePaging(page, pageSize);

		int totalResults = movieRepository.countMoviesByGenre(genreId);

		if (totalResults == 0) {
			return new MoviesPageState(page, pageSize, 0, List.of());
		}

		List<String> movieIds = movieRepository.findMovieIdsByGenre(genreId, page, pageSize);

		if (movieIds.isEmpty()) {
			return new MoviesPageState(page, pageSize, totalResults, List.of());
		}

		List<Record5<String, String, Integer, String, Double>> rows = movieRepository.findMovieRows(movieIds);

		List<Movie> movies = new ArrayList<>();

		for (String movieId : movieIds) {
			Record5<String, String, Integer, String, Double> row = rows.stream()
					.filter(r -> movieId.equals(r.get(0, String.class)))
					.findFirst()
					.orElse(null);

			if (row != null) {
				movies.add(new Movie(
						row.get(0, String.class),
						row.get(1, String.class),
						row.get(2, Integer.class),
						row.get(3, String.class),
						row.get(4, Double.class),
						movieRepository.findGenresByMovieId(movieId),
						movieRepository.findStarsByMovieId(movieId)));
			}
		}

		return new MoviesPageState(page, pageSize, totalResults, movies);
	}


	/**
     * Browse movies by first letter of title with pagination.
     *
     * Logic:
     * - Receives: startsWith, page, pageSize
     *
     * 1) Validate page and pageSize — throws IllegalArgumentException if invalid
     * 2) Return empty page if startsWith is null or blank
     * 3) Count total movies whose title starts with the given letter
     * 4) Return empty page if no movies found
     * 5) Fetch movie IDs matching the first letter for the requested page
     * 6) Fetch full movie rows for those IDs
     * 7) For each movie, fetch its genres and stars
     * 8) Return paged result
     *
     * @param startsWith "A"
     * @param page       1
     * @param pageSize   20
     *
     * @return {
     *         "page": 1,
     *         "pageSize": 20,
     *         "totalResults": 3,
     *         "totalPages": 1,
     *         "hasPrev": false,
     *         "hasNext": false,
     *         "movies": [
     *           {
     *             "id": "tt0344779",
     *             "title": "A",
     *             "year": 2002,
     *             "director": "Darren Almond",
     *             "rating": 0.0,
     *             "genres": [],
     *             "stars":  []
     *           }
     *         ]
     *         }
     */
	@Override
	@Cacheable(value = "moviesByFirstLetter", key = "{#startsWith, #page, #pageSize}")
	public MoviesPageState browseMoviesByFirstLetter(String startsWith, int page, int pageSize) {
		System.out.println("[CACHE MISS] browseMoviesByFirstLetter - startsWith: " + startsWith + " page: " + page);

		// Validate and sanitize input parameters for pagination and filtering.
		validatePaging(page, pageSize);

		if (startsWith == null || startsWith.isBlank()) {
			return new MoviesPageState(page, pageSize, 0, List.of());
		}

		int totalResults = movieRepository.countMoviesByFirstLetter(startsWith);

		if (totalResults == 0) {
			return new MoviesPageState(page, pageSize, 0, List.of());
		}

		// fetch movie IDs that match the first letter filter with pagination applied at
		// the database level for efficiency.
		List<String> movieIds = movieRepository.findMovieIdsByFirstLetter(startsWith, page, pageSize);

		if (movieIds.isEmpty()) {
			return new MoviesPageState(page, pageSize, totalResults, List.of());
		}

		List<Record5<String, String, Integer, String, Double>> rows = movieRepository.findMovieRows(movieIds);

		List<Movie> movies = new ArrayList<>();

		for (String movieId : movieIds) {
			Record5<String, String, Integer, String, Double> row = rows.stream()
					.filter(r -> movieId.equals(r.get(0, String.class)))
					.findFirst()
					.orElse(null);

			if (row != null) {
				movies.add(new Movie(
						row.get(0, String.class),
						row.get(1, String.class),
						row.get(2, Integer.class),
						row.get(3, String.class),
						row.get(4, Double.class),
						movieRepository.findGenresByMovieId(movieId),
						movieRepository.findStarsByMovieId(movieId)));
			}
		}

		return new MoviesPageState(page, pageSize, totalResults, movies);
	}

	/**
     * Get a single movie by its ID.
     *
     * Logic:
     * - Receives: movieId (String)
     *
     * 1) Validate movieId is not null or blank — throws IllegalArgumentException if invalid
     * 2) Fetch movie row by ID — return null if not found
     * 3) Build Movie object from row
     * 4) Fetch genres and stars for the movie
     * 5) Return complete movie with genres and stars
     *
     * @param movieId "tt0378947"
     *
     * @return {
     *         "id": "tt0378947",
     *         "title": "Melinda and Melinda",
     *         "year": 2004,
     *         "director": "Woody Allen",
     *         "rating": 6.5,
     *         "genres": [
     *           { "id": 6,  "name": "Comedy"  },
     *           { "id": 9,  "name": "Drama"   },
     *           { "id": 18, "name": "Romance" }
     *         ],
     *         "stars": [
     *           { "id": "nm0000095", "name": "Woody Allen",      "birthYear": 1935 },
     *           { "id": "nm0002071", "name": "Will Ferrell",     "birthYear": 1967 },
     *           { "id": "nm0001728", "name": "Wallace Shawn",    "birthYear": 1943 }
     *         ]
     *         }
     */
	@Override
	@Cacheable(value = "movieById", key = "#movieId")
	public Movie getMovieById(String movieId) {
		System.out.println("[CACHE MISS] getMovieById - movieId: " + movieId);
		if (movieId == null || movieId.isBlank()) {
			throw new IllegalArgumentException("movieId must not be null or blank");
		}

		var movieRowOpt = movieRepository.findMovieRowById(movieId);

		if (movieRowOpt.isEmpty()) {
			return null;
		}

		var row = movieRowOpt.get();

		Movie movie = new Movie();
		movie.setId(row.get(0, String.class));
		movie.setTitle(row.get(1, String.class));
		movie.setYear(row.get(2, Integer.class));
		movie.setDirector(row.get(3, String.class));
		movie.setRating(row.get(4, Double.class));

		movie.setGenres(movieRepository.findGenresByMovieId(movieId));
		movie.setStars(movieRepository.findStarsByMovieId(movieId));

		return movie;
	}

	private void validatePaging(int page, int pageSize) {
		if (page < 1) {
			throw new IllegalArgumentException("Page must be greater than or equal to 1.");
		}

		if (pageSize < 1 || pageSize > 100) {
			throw new IllegalArgumentException("Page size must be between 1 and 100.");
		}
	}

	private String normalize(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}

}
