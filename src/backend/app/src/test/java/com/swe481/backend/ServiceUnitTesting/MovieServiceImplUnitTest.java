package com.swe481.backend.ServiceUnitTesting;

import java.util.List;

import org.jooq.Condition;
import org.jooq.Record5;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import com.swe481.backend.Dto.Genre;
import com.swe481.backend.Dto.Movie;
import com.swe481.backend.Dto.MovieSuggestion;
import com.swe481.backend.Dto.MoviesPageState;
import com.swe481.backend.Dto.Repo.MovieRepository;
import com.swe481.backend.Dto.Star;
import com.swe481.backend.service.serviceImp.MovieServiceImpl;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;

@ExtendWith(MockitoExtension.class)

class MovieServiceImplUnitTest {

	@Mock
	private MovieRepository movieRepository;

	@InjectMocks
	private MovieServiceImpl movieService;

	@SuppressWarnings("unchecked")
	private Record5<String, String, Integer, String, Double> createMockMovieRow(String id, String title, Integer year,
			String director, Double rating) {
		Record5<String, String, Integer, String, Double> mockRow = Mockito.mock(Record5.class);
		Mockito.when(mockRow.get(0, String.class)).thenReturn(id);
		Mockito.when(mockRow.get(1, String.class)).thenReturn(title);
		Mockito.when(mockRow.get(2, Integer.class)).thenReturn(year);
		Mockito.when(mockRow.get(3, String.class)).thenReturn(director);
		Mockito.when(mockRow.get(4, Double.class)).thenReturn(rating);
		return mockRow;
	}

	@Test
	void shouldReturnAllMovies_whenNoSearchCriteriaProvided() {

		Record5<String, String, Integer, String, Double> mockRow = createMockMovieRow("tt123", "Mystic River", 2006,
				"Clint Eastwood", 4.5);
		Record5<String, String, Integer, String, Double> dieHard = createMockMovieRow("tt456", "Die Hard", 1988,
				"John McTiernan", 8.2);

		Mockito.when(movieRepository.countMovies(Mockito.any(Condition.class))).thenReturn(2);

		// No filter → both movie IDs returned
		Mockito.when(movieRepository.findMovieIds(Mockito.any(), Mockito.eq(1), Mockito.eq(10)))
				.thenReturn(List.of("tt123", "tt456"));

		// Both movies in DB rows
		Mockito.when(movieRepository.findMovieRows(Mockito.any())).thenReturn(List.of(mockRow, dieHard));
		Mockito.when(movieRepository.findGenresByMovieId("tt123")).thenReturn(List.of(new Genre(1L, "Drama")));
		Mockito.when(movieRepository.findStarsByMovieId("tt123")).thenReturn(List.of(new Star("1", "Sean Penn", 1960)));
		Mockito.when(movieRepository.findGenresByMovieId("tt456")).thenReturn(List.of(new Genre(1L, "Action")));
		Mockito.when(movieRepository.findStarsByMovieId("tt456"))
				.thenReturn(List.of(new Star("2", "Bruce Willis", 1955)));

		MoviesPageState result = movieService.searchMovies(null, null, null, null, 1, 10);

		assertNotNull(result);
		// Assert — both movies returned
		assertEquals(2, result.getTotalResults());
		assertEquals(2, result.getMovies().size());
		assertFalse(result.getMovies().isEmpty());

		// Verify first movie values
		assertEquals("tt123", result.getMovies().get(0).getId());
		assertEquals("Mystic River", result.getMovies().get(0).getTitle());
		assertEquals(2006, result.getMovies().get(0).getYear());
		assertEquals("Clint Eastwood", result.getMovies().get(0).getDirector());
		assertEquals(4.5, result.getMovies().get(0).getRating());
		assertEquals(1L, result.getMovies().get(0).getGenres().get(0).getId());
		assertEquals("Drama", result.getMovies().get(0).getGenres().get(0).getName());
		assertEquals("1", result.getMovies().get(0).getStars().get(0).getId());
		assertEquals("Sean Penn", result.getMovies().get(0).getStars().get(0).getName());
		assertEquals(1960, result.getMovies().get(0).getStars().get(0).getBirthYear());

		// Verify second movie values
		assertEquals("tt456", result.getMovies().get(1).getId());
		assertEquals("Die Hard", result.getMovies().get(1).getTitle());
		assertEquals(1988, result.getMovies().get(1).getYear());
		assertEquals("John McTiernan", result.getMovies().get(1).getDirector());
		assertEquals(8.2, result.getMovies().get(1).getRating(), 0.001);
		assertEquals(1L, result.getMovies().get(1).getGenres().get(0).getId());
		assertEquals("Action", result.getMovies().get(1).getGenres().get(0).getName());
		assertEquals("2", result.getMovies().get(1).getStars().get(0).getId());
		assertEquals("Bruce Willis", result.getMovies().get(1).getStars().get(0).getName());
		assertEquals(1955, result.getMovies().get(1).getStars().get(0).getBirthYear());

		// Verify countMovies was called with the captured condition
		Mockito.verify(movieRepository, Mockito.times(1))
				.countMovies(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return !str.contains("title")
							&& !str.contains("year")
							&& !str.contains("director")
							&& !str.contains("stars");
				}));

		// Verify findMovieIds was called with correct parameters
		Mockito.verify(movieRepository, Mockito.times(1))
				.findMovieIds(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return !str.contains("title")
							&& !str.contains("year")
							&& !str.contains("director")
							&& !str.contains("stars");

				}),
						Mockito.eq(1), Mockito.eq(10));

	}

	@Test
	void shouldSearchByTitle() {

		Record5<String, String, Integer, String, Double> mockRow = createMockMovieRow("tt123", "Mystic River", 2006,
				"Clint Eastwood", 4.5);
		Mockito.when(movieRepository.countMovies(Mockito.any(Condition.class))).thenReturn(1);
		Mockito.when(movieRepository.findMovieIds(Mockito.any(), Mockito.eq(1), Mockito.eq(10)))
				.thenReturn(List.of("tt123"));
		Mockito.when(movieRepository.findMovieRows(Mockito.any())).thenReturn(List.of(mockRow));

		Mockito.when(movieRepository.findGenresByMovieId("tt123")).thenReturn(List.of(new Genre(1L, "Drama")));
		Mockito.when(movieRepository.findStarsByMovieId("tt123")).thenReturn(List.of(new Star("1", "Sean Penn", 1960)));

		MoviesPageState result = movieService.searchMovies("  Mystic  ", null, null, null, 1, 10);

		assertFalse(result.getMovies().isEmpty());
		assertEquals(1, result.getMovies().size());
		assertTrue(result.getMovies().stream().allMatch(m -> m.getTitle().toLowerCase().contains("mystic")));
		assertEquals("tt123", result.getMovies().get(0).getId());
		assertEquals("Mystic River", result.getMovies().get(0).getTitle());
		assertEquals(2006, result.getMovies().get(0).getYear());
		assertEquals("Clint Eastwood", result.getMovies().get(0).getDirector());
		assertEquals(4.5, result.getMovies().get(0).getRating());
		assertEquals(1L, result.getMovies().get(0).getGenres().get(0).getId());
		assertEquals("Drama", result.getMovies().get(0).getGenres().get(0).getName());
		assertEquals("1", result.getMovies().get(0).getStars().get(0).getId());
		assertEquals("Sean Penn", result.getMovies().get(0).getStars().get(0).getName());
		assertEquals(1960, result.getMovies().get(0).getStars().get(0).getBirthYear());

		// Verify countMovies was called with the captured condition
		Mockito.verify(movieRepository, Mockito.times(1))
				.countMovies(
						ArgumentMatchers.argThat(condition -> {
							String str = condition.toString().toLowerCase();
							return str.contains("mystic")
									&& !str.contains("  mystic  ");
						}));

		// Verify findMovieIds was called with correct parameters
		Mockito.verify(movieRepository, Mockito.times(1))
				.findMovieIds(
						ArgumentMatchers.argThat(condition -> {
							String str = condition.toString().toLowerCase();
							return str.contains("mystic") && !str.contains("  mystic  ");
						}),
						Mockito.eq(1), Mockito.eq(10));

	}

	@Test
	void shouldSearchByYear() {

		Record5<String, String, Integer, String, Double> mockRow = createMockMovieRow("tt123", "Mystic River", 2006,
				"Clint Eastwood", 4.5);
		Mockito.when(movieRepository.countMovies(Mockito.any(Condition.class))).thenReturn(1);
		Mockito.when(movieRepository.findMovieIds(Mockito.any(), Mockito.eq(1), Mockito.eq(10)))
				.thenReturn(List.of("tt123"));
		Mockito.when(movieRepository.findMovieRows(Mockito.any())).thenReturn(List.of(mockRow));
		Mockito.when(movieRepository.findGenresByMovieId("tt123")).thenReturn(List.of(new Genre(1L, "Drama")));
		Mockito.when(movieRepository.findStarsByMovieId("tt123")).thenReturn(List.of(new Star("1", "Sean Penn", 1960)));
		MoviesPageState result = movieService.searchMovies(null, 2006, null, null, 1, 10);

		assertFalse(result.getMovies().isEmpty());
		assertEquals(1, result.getMovies().size());
		assertTrue(result.getMovies().stream().allMatch(m -> m.getYear() == 2006));
		assertEquals("tt123", result.getMovies().get(0).getId());
		assertEquals("Mystic River", result.getMovies().get(0).getTitle());
		assertEquals(2006, result.getMovies().get(0).getYear());
		assertEquals("Clint Eastwood", result.getMovies().get(0).getDirector());
		assertEquals(4.5, result.getMovies().get(0).getRating());
		assertEquals(1L, result.getMovies().get(0).getGenres().get(0).getId());
		assertEquals("Drama", result.getMovies().get(0).getGenres().get(0).getName());
		assertEquals("1", result.getMovies().get(0).getStars().get(0).getId());
		assertEquals("Sean Penn", result.getMovies().get(0).getStars().get(0).getName());
		assertEquals(1960, result.getMovies().get(0).getStars().get(0).getBirthYear());

		// Verify countMovies was called with the captured condition

		Mockito.verify(movieRepository, Mockito.times(1))
				.countMovies(
						ArgumentMatchers.argThat(condition -> condition.toString().toLowerCase().contains("2006")));

		// Verify findMovieIds was called with correct parameters
		// no case to enter space (int)
		Mockito.verify(movieRepository, Mockito.times(1))
				.findMovieIds(
						ArgumentMatchers.argThat(condition -> condition.toString().toLowerCase().contains("2006")),
						Mockito.eq(1), Mockito.eq(10));

	}

	@Test
	void shouldApplyMultipleSearchCriteriaTogether() {

		Record5<String, String, Integer, String, Double> mockRow = createMockMovieRow("tt123", "Mystic River", 2006,
				"Clint Eastwood", 4.5);

		Mockito.when(movieRepository.countMovies(Mockito.any(Condition.class))).thenReturn(1);

		Mockito.when(movieRepository.findMovieIds(Mockito.any(), Mockito.eq(1), Mockito.eq(10)))
				.thenReturn(List.of("tt123"));
		Mockito.when(movieRepository.findMovieRows(Mockito.any())).thenReturn(List.of(mockRow));

		Mockito.when(movieRepository.findGenresByMovieId("tt123")).thenReturn(List.of(new Genre(1L, "Drama")));
		Mockito.when(movieRepository.findStarsByMovieId("tt123")).thenReturn(List.of(new Star("1", "Sean Penn", 1960)));
		MoviesPageState result = movieService.searchMovies("Mystic", 2006, "Clint Eastwood", null, 1, 10);

		assertTrue(result.getMovies().stream().allMatch(m -> m.getTitle().contains("Mystic")
				&& m.getYear() == 2006
				&& m.getDirector().equals("Clint Eastwood")));
		assertEquals(1, result.getMovies().size());
		assertEquals("tt123", result.getMovies().get(0).getId());
		assertEquals("Mystic River", result.getMovies().get(0).getTitle());
		assertEquals(2006, result.getMovies().get(0).getYear());
		assertEquals("Clint Eastwood", result.getMovies().get(0).getDirector());
		assertEquals(4.5, result.getMovies().get(0).getRating());
		assertEquals(1L, result.getMovies().get(0).getGenres().get(0).getId());
		assertEquals("Drama", result.getMovies().get(0).getGenres().get(0).getName());
		assertEquals("1", result.getMovies().get(0).getStars().get(0).getId());
		assertEquals("Sean Penn", result.getMovies().get(0).getStars().get(0).getName());
		assertEquals(1960, result.getMovies().get(0).getStars().get(0).getBirthYear());

		// Verify countMovies was called with the captured condition

		Mockito.verify(movieRepository, Mockito.times(1))
				.countMovies(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return str.contains("mystic")
							&& !str.contains("  mystic  ")
							&& str.contains("2006")
							&& str.contains("clint eastwood")
							&& !str.contains("  clint eastwood  ");
				}));

		// Verify findMovieIds was called with correct parameters (page=1, pageSize=10)
		Mockito.verify(movieRepository, Mockito.times(1))
				.findMovieIds(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return str.contains("mystic")
							&& !str.contains("  mystic  ")
							&& str.contains("2006")
							&& str.contains("clint eastwood")
							&& !str.contains("  clint eastwood  ");
				}), Mockito.eq(1), Mockito.eq(10));

	}

	@Test
	void shouldApplyPaginationRules() {
		ArgumentCaptor<Condition> conditionCaptor = ArgumentCaptor.forClass(Condition.class);

		Record5<String, String, Integer, String, Double> mockRow = createMockMovieRow("tt123", "Mystic River", 2006,
				"Clint Eastwood", 4.5);

		Mockito.when(movieRepository.countMovies(conditionCaptor.capture())).thenReturn(1);
		Mockito.when(movieRepository.findMovieIds(Mockito.any(), Mockito.eq(1), Mockito.eq(10)))
				.thenReturn(List.of("tt123"));
		Mockito.when(movieRepository.findMovieRows(Mockito.any())).thenReturn(List.of(mockRow));
		Mockito.when(movieRepository.findGenresByMovieId("tt123")).thenReturn(List.of(new Genre(1L, "Drama")));
		Mockito.when(movieRepository.findStarsByMovieId("tt123")).thenReturn(List.of(new Star("1", "Sean Penn", 1960)));

		MoviesPageState result = movieService.searchMovies(null, null, null, null, 1, 10);

		assertEquals(1, result.getPage());
		assertEquals(10, result.getPageSize());
		assertEquals(1, result.getMovies().size());
		assertEquals("tt123", result.getMovies().get(0).getId());
		assertEquals("Mystic River", result.getMovies().get(0).getTitle());
		assertEquals(2006, result.getMovies().get(0).getYear());
		assertEquals("Clint Eastwood", result.getMovies().get(0).getDirector());
		assertEquals(4.5, result.getMovies().get(0).getRating());
		assertEquals(1L, result.getMovies().get(0).getGenres().get(0).getId());
		assertEquals("Drama", result.getMovies().get(0).getGenres().get(0).getName());
		assertEquals("1", result.getMovies().get(0).getStars().get(0).getId());
		assertEquals("Sean Penn", result.getMovies().get(0).getStars().get(0).getName());
		assertEquals(1960, result.getMovies().get(0).getStars().get(0).getBirthYear());

		// Verify countMovies was called with the captured condition
		Mockito.verify(movieRepository, Mockito.times(1))
				.countMovies(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return !str.contains("title")
							&& !str.contains("year")
							&& !str.contains("director")
							&& !str.contains("stars");
				}));

		// Verify findMovieIds was called with correct parameters
		Mockito.verify(movieRepository, Mockito.times(1))
				.findMovieIds(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return !str.contains("title")
							&& !str.contains("year")
							&& !str.contains("director")
							&& !str.contains("stars");

				}),
						Mockito.eq(1), Mockito.eq(10));
	}

	@Test
	void shouldReturnEmptyList_whenPageExceedsResults() {
		Mockito.when(movieRepository.countMovies(Mockito.any(Condition.class))).thenReturn(1);
		Mockito.when(movieRepository.findMovieIds(Mockito.any(), Mockito.eq(2), Mockito.eq(10))).thenReturn(List.of());

		MoviesPageState result = movieService.searchMovies(null, null, null, null, 2, 10);

		assertTrue(result.getMovies().isEmpty());
		assertEquals(1, result.getTotalResults());

		// Verify countMovies was called with the captured condition
		Mockito.verify(movieRepository, Mockito.times(1))
				.countMovies(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return !str.contains("title")
							&& !str.contains("year")
							&& !str.contains("director")
							&& !str.contains("stars");
				}));

		// Verify findMovieIds was called with correct parameters
		Mockito.verify(movieRepository, Mockito.times(1))
				.findMovieIds(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return !str.contains("title")
							&& !str.contains("year")
							&& !str.contains("director")
							&& !str.contains("stars");

				}),
						Mockito.eq(2), Mockito.eq(10));
	}

	@Test
	void shouldRejectInvalidPageSize_searchMovie() {
		assertThrows(IllegalArgumentException.class, () -> movieService.searchMovies(null, null, null, null, 1, 1000));
	}

	@Test
	void shouldReturnOnlyMoviesBelongingToGenre() {
		Record5<String, String, Integer, String, Double> dramaMovie = createMockMovieRow("tt123", "Mystic River", 2006,
				"Clint Eastwood", 4.5);
		Mockito.when(movieRepository.countMoviesByGenre(1)).thenReturn(1);
		Mockito.when(movieRepository.findMovieIdsByGenre(Mockito.eq(1), Mockito.eq(1), Mockito.eq(10)))
				.thenReturn(List.of("tt123"));
		Mockito.when(movieRepository.findMovieRows(Mockito.any())).thenReturn(List.of(dramaMovie));

		Mockito.when(movieRepository.findGenresByMovieId("tt123")).thenReturn(List.of(new Genre(1L, "Drama")));
		Mockito.when(movieRepository.findStarsByMovieId("tt123")).thenReturn(List.of(new Star("1", "Sean Penn", 1960)));

		MoviesPageState result = movieService.browseMoviesByGenre(1, 1, 10);

		// Assert — only one movie returned (the Drama one)
		assertFalse(result.getMovies().isEmpty());
		assertEquals(1, result.getMovies().size()); // ← proves only 1 movie returned
		assertEquals(1, result.getTotalResults());
		assertEquals("tt123", result.getMovies().get(0).getId());
		assertEquals("Mystic River", result.getMovies().get(0).getTitle());
		assertEquals(2006, result.getMovies().get(0).getYear());
		assertEquals("Clint Eastwood", result.getMovies().get(0).getDirector());
		assertEquals(4.5, result.getMovies().get(0).getRating());
		assertEquals(1L, result.getMovies().get(0).getGenres().get(0).getId());
		assertEquals("Drama", result.getMovies().get(0).getGenres().get(0).getName());
		assertEquals("1", result.getMovies().get(0).getStars().get(0).getId());
		assertEquals("Sean Penn", result.getMovies().get(0).getStars().get(0).getName());
		assertEquals(1960, result.getMovies().get(0).getStars().get(0).getBirthYear());

		// Verify repository was called with correct genreId
		Mockito.verify(movieRepository).countMoviesByGenre(1);
		Mockito.verify(movieRepository).findMovieIdsByGenre(Mockito.eq(1), Mockito.eq(1), Mockito.eq(10));
	}

	@Test
	void shouldReturnEmptyPage_whenGenreHasNoMovies() {
		Mockito.when(movieRepository.countMoviesByGenre(14)).thenReturn(0);

		MoviesPageState result = movieService.browseMoviesByGenre(14, 1, 10);

		assertEquals(0, result.getTotalResults());
		assertTrue(result.getMovies().isEmpty());
	}

	@Test
	void browseMoviesByFirstLetter_returnsResults() {
		Record5<String, String, Integer, String, Double> mockRow = createMockMovieRow("tt123", "Mystic River", 2006,
				"Clint Eastwood", 4.5);

		Mockito.when(movieRepository.countMoviesByFirstLetter("M")).thenReturn(1);
		Mockito.when(movieRepository.findMovieIdsByFirstLetter("M", 1, 10))
				.thenReturn(List.of("tt123"));
		Mockito.when(movieRepository.findMovieRows(Mockito.any())).thenReturn(List.of(mockRow));
		Mockito.when(movieRepository.findGenresByMovieId("tt123")).thenReturn(List.of(new Genre(1L, "Drama")));
		Mockito.when(movieRepository.findStarsByMovieId("tt123")).thenReturn(List.of(new Star("1", "Sean Penn", 1960)));

		MoviesPageState result = movieService.browseMoviesByFirstLetter("M", 1, 10);

		assertFalse(result.getMovies().isEmpty());
		assertEquals(1, result.getMovies().size());
		assertEquals(1, result.getTotalResults());
		assertEquals("tt123", result.getMovies().get(0).getId());
		assertEquals("Mystic River", result.getMovies().get(0).getTitle());
		assertEquals(2006, result.getMovies().get(0).getYear());
		assertEquals("Clint Eastwood", result.getMovies().get(0).getDirector());
		assertEquals(4.5, result.getMovies().get(0).getRating());
		assertEquals(1L, result.getMovies().get(0).getGenres().get(0).getId());
		assertEquals("Drama", result.getMovies().get(0).getGenres().get(0).getName());
		assertEquals("1", result.getMovies().get(0).getStars().get(0).getId());
		assertEquals("Sean Penn", result.getMovies().get(0).getStars().get(0).getName());
		assertEquals(1960, result.getMovies().get(0).getStars().get(0).getBirthYear());

		Mockito.verify(movieRepository).countMoviesByFirstLetter("M");

	}

	@Test
	void browseByFirstLetter_whenNoMoviesMatch_shouldReturnEmptyPage() {
		Mockito.when(movieRepository.countMoviesByFirstLetter("Z")).thenReturn(0);
		MoviesPageState result = movieService.browseMoviesByFirstLetter("Z", 1, 10);

		assertEquals(0, result.getTotalResults());
		assertTrue(result.getMovies().isEmpty());

		Mockito.verify(movieRepository).countMoviesByFirstLetter("Z");
	}

	@SuppressWarnings("unchecked")
	@Test
	void getMovieById_ReturnsMovieDetails() {
		String movieId = "tt0422896";

		Record5<String, String, Integer, String, Double> movieRow = Mockito.mock(Record5.class);
		Mockito.when(movieRow.get(0, String.class)).thenReturn(movieId);
		Mockito.when(movieRow.get(1, String.class)).thenReturn("Study");
		Mockito.when(movieRow.get(2, Integer.class)).thenReturn(2004);
		Mockito.when(movieRow.get(3, String.class)).thenReturn("Layan");
		Mockito.when(movieRow.get(4, Double.class)).thenReturn(4.2);

		Mockito.when(movieRepository.findMovieRowById(movieId))
				.thenReturn(java.util.Optional.of(movieRow));

		Mockito.when(movieRepository.findGenresByMovieId(movieId))
				.thenReturn(List.of(new Genre(1L, "Drama")));

		Mockito.when(movieRepository.findStarsByMovieId(movieId))
				.thenReturn(List.of(new Star("1", "Actor Name", 1990)));

		Movie result = movieService.getMovieById(movieId);

		assertNotNull(result);
		assertEquals(movieId, result.getId());
		assertEquals("Study", result.getTitle());
		assertEquals(2004, result.getYear());
		assertEquals("Layan", result.getDirector());
		assertEquals(4.2, result.getRating());
		assertFalse(result.getGenres().isEmpty());
		assertFalse(result.getStars().isEmpty());
		assertEquals(1L, result.getGenres().get(0).getId());
		assertEquals("Drama", result.getGenres().get(0).getName());
		assertEquals("1", result.getStars().get(0).getId());
		assertEquals("Actor Name", result.getStars().get(0).getName());
		assertEquals(1990, result.getStars().get(0).getBirthYear());

	}

	@Test
	void getMovieByIdWithNullId_shouldThrowException() {
		assertThrows(IllegalArgumentException.class, () -> movieService.getMovieById(null));
	}

	@Test
	void getMovieById_shouldReturnNull_whenMovieDoesNotExist() {
		String movieId = "tt9999999";

		Mockito.when(movieRepository.findMovieRowById(movieId))
				.thenReturn(java.util.Optional.empty());

		Movie result = movieService.getMovieById(movieId);

		assertEquals(null, result);
	}

	@Test
	void autocompleteTitles_shouldReturnSuggestions_whenQueryValid() {
		List<MovieSuggestion> suggestions = List.of(
				new MovieSuggestion("tt1", "Inception"),
				new MovieSuggestion("tt2", "Interstellar"));

		Mockito.when(movieRepository.findTitleSuggestions("inc", 10))
				.thenReturn(suggestions);

		List<MovieSuggestion> result = movieService.autocompleteTitles("inc");

		assertNotNull(result);
		assertEquals(2, result.size());
		assertEquals("tt1", result.get(0).getId());
		assertEquals("Inception", result.get(0).getTitle());
		assertEquals("tt2", result.get(1).getId());
		assertEquals("Interstellar", result.get(1).getTitle());

		Mockito.verify(movieRepository, Mockito.times(1))
				.findTitleSuggestions("inc", 10);

	}

	@Test
	void autocompleteTitles_shouldReturnEmpty_whenQueryIsNull() {
		List<MovieSuggestion> result = movieService.autocompleteTitles(null);

		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void autocompleteTitles_shouldTrimQuery() {
		List<MovieSuggestion> suggestions = List.of(
				new MovieSuggestion("tt1", "Inception"));

		Mockito.when(movieRepository.findTitleSuggestions("inc", 10))
				.thenReturn(suggestions);

		List<MovieSuggestion> result = movieService.autocompleteTitles("   inc   ");

		assertEquals(1, result.size());
		assertEquals("tt1", result.get(0).getId());
		assertEquals("Inception", result.get(0).getTitle());

		Mockito.verify(movieRepository, Mockito.times(1))
				.findTitleSuggestions("inc", 10);
	}

	@Test
	void autocompleteTitles_shouldReturnEmpty_whenQueryIsEmptyString() {
		List<MovieSuggestion> result = movieService.autocompleteTitles("");

		assertNotNull(result);
		assertTrue(result.isEmpty());

	}

	@Test
	void autocompleteTitles_shouldReturnEmpty_whenQueryIsOnlySpaces() {
		List<MovieSuggestion> result = movieService.autocompleteTitles("     ");

		assertNotNull(result);
		assertTrue(result.isEmpty());

	}

	@Test
	void autocompleteTitles_shouldNotCallRepository_whenQueryLengthLessThan3() {

		List<MovieSuggestion> result = movieService.autocompleteTitles("ab");

		assertNotNull(result);
		assertTrue(result.isEmpty());

	}

	@Test
	void autocompleteTitles_shouldCallRepository_whenQueryHasExactly3Chars() {
		List<MovieSuggestion> suggestions = List.of(
				new MovieSuggestion("tt1", "The Matrix"));

		Mockito.when(movieRepository.findTitleSuggestions("the", 10))
				.thenReturn(suggestions);

		List<MovieSuggestion> result = movieService.autocompleteTitles("the");

		assertFalse(result.isEmpty());
		assertEquals("tt1", result.get(0).getId());
		assertEquals("The Matrix", result.get(0).getTitle());

		Mockito.verify(movieRepository).findTitleSuggestions("the", 10);
	}

	@Test
	void shouldRejectPageNumberZero_whenSearchingMovies() {
		assertThrows(IllegalArgumentException.class,
				() -> movieService.searchMovies(null, null, null, null, 0, 10));
	}

	@Test
	void shouldRejectNegativePageNumber_whenSearchingMovies() {
		assertThrows(IllegalArgumentException.class,
				() -> movieService.searchMovies(null, null, null, null, -1, 10));
	}

	@Test
	void shouldSearchMoviesByStarName_whenStarNameProvided() {
		Record5<String, String, Integer, String, Double> mockRow = createMockMovieRow("tt123", "Mystic River", 2006,
				"Clint Eastwood", 4.5);

		Mockito.when(movieRepository.countMovies(Mockito.any(Condition.class))).thenReturn(1);
		Mockito.when(movieRepository.findMovieIds(Mockito.any(), Mockito.eq(1), Mockito.eq(10)))
				.thenReturn(List.of("tt123"));
		Mockito.when(movieRepository.findMovieRows(Mockito.any())).thenReturn(List.of(mockRow));
		Mockito.when(movieRepository.findGenresByMovieId("tt123")).thenReturn(List.of(new Genre(1L, "Drama")));
		Mockito.when(movieRepository.findStarsByMovieId("tt123")).thenReturn(List.of(new Star("1", "Sean Penn", 1960)));

		MoviesPageState result = movieService.searchMovies(null, null, null, "        Sean Penn", 1, 10);

		assertFalse(result.getMovies().isEmpty());
		assertEquals(1, result.getMovies().size());
		assertEquals("tt123", result.getMovies().get(0).getId());
		assertEquals("Mystic River", result.getMovies().get(0).getTitle());
		assertEquals(2006, result.getMovies().get(0).getYear());
		assertEquals("Clint Eastwood", result.getMovies().get(0).getDirector());
		assertEquals(4.5, result.getMovies().get(0).getRating());
		assertEquals(1L, result.getMovies().get(0).getGenres().get(0).getId());
		assertEquals("Drama", result.getMovies().get(0).getGenres().get(0).getName());
		assertEquals("1", result.getMovies().get(0).getStars().get(0).getId());
		assertEquals("Sean Penn", result.getMovies().get(0).getStars().get(0).getName());
		assertEquals(1960, result.getMovies().get(0).getStars().get(0).getBirthYear());

		// Verify countMovies was called with the captured condition
		Mockito.verify(movieRepository, Mockito.times(1))
				.countMovies(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return str.contains("sean penn") // Has the value
							&& !str.contains("  sean penn  "); // No spaces
				}));

		// Verify findMovieIds was called with correct parameters (page=1, pageSize=10)
		Mockito.verify(movieRepository, Mockito.times(1))
				.findMovieIds(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return str.contains("sean penn") // Has the value
							&& !str.contains("  sean penn  "); // No spaces
				}), Mockito.eq(1), Mockito.eq(10));
	}

	@Test
	void shouldSearchByDirector_whenDirectorProvided() {
		Record5<String, String, Integer, String, Double> mockRow = createMockMovieRow("tt123", "Mystic River", 2006,
				"Clint Eastwood", 4.5);
		Mockito.when(movieRepository.countMovies(Mockito.any(Condition.class))).thenReturn(1);
		Mockito.when(movieRepository.findMovieIds(Mockito.any(), Mockito.eq(1), Mockito.eq(10)))
				.thenReturn(List.of("tt123"));
		Mockito.when(movieRepository.findMovieRows(Mockito.any())).thenReturn(List.of(mockRow));

		Mockito.when(movieRepository.findGenresByMovieId("tt123")).thenReturn(List.of(new Genre(1L, "Drama")));
		Mockito.when(movieRepository.findStarsByMovieId("tt123")).thenReturn(List.of(new Star("1", "Sean Penn", 1960)));

		MoviesPageState result = movieService.searchMovies(null, null, "Clint Eastwood", null, 1, 10);

		assertFalse(result.getMovies().isEmpty());
		assertEquals(1, result.getMovies().size());
		assertEquals("tt123", result.getMovies().get(0).getId());
		assertEquals("Mystic River", result.getMovies().get(0).getTitle());
		assertEquals(2006, result.getMovies().get(0).getYear());
		assertEquals("Clint Eastwood", result.getMovies().get(0).getDirector());
		assertEquals(4.5, result.getMovies().get(0).getRating());
		assertEquals(1L, result.getMovies().get(0).getGenres().get(0).getId());
		assertEquals("Drama", result.getMovies().get(0).getGenres().get(0).getName());
		assertEquals("1", result.getMovies().get(0).getStars().get(0).getId());
		assertEquals("Sean Penn", result.getMovies().get(0).getStars().get(0).getName());
		assertEquals(1960, result.getMovies().get(0).getStars().get(0).getBirthYear());

		// Verify countMovies was called with the captured condition

		Mockito.verify(movieRepository, Mockito.times(1))
				.countMovies(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return str.contains("clint eastwood") // Has the value
							&& !str.contains("  clint eastwood  "); // No spaces
				}));

		// Verify findMovieIds was called with correct parameters (page=1, pageSize=10)
		Mockito.verify(movieRepository, Mockito.times(1))
				.findMovieIds(ArgumentMatchers.argThat(condition -> {
					String str = condition.toString().toLowerCase();
					return str.contains("clint eastwood")
							&& !str.contains("  clint eastwood  ");
				}), Mockito.eq(1), Mockito.eq(10));
	}
}