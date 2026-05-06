package com.swe481.backend.ServiceUnitTesting;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.swe481.backend.Dto.Genre;
import com.swe481.backend.Dto.Repo.MovieRepository;
import com.swe481.backend.service.serviceImp.GenreServiceImpl;

@ExtendWith(MockitoExtension.class)
public class GenreServiceImplUnitTest {

    @Mock
    private MovieRepository movieRepository;

    private GenreServiceImpl genreService;

    @BeforeEach
    void setUp() {
        genreService = new GenreServiceImpl(movieRepository);
    }


    @Test
    void getAllGenres_returnsCorrectValues() {
        // Arrange
        when(movieRepository.findAllGenres()).thenReturn(List.of(
                new Genre(10L, "Family"),
                new Genre(2L, "Action")
        ));

        // Act
        List<Genre> result = genreService.getAllGenres();

        // Assert — verify correct size
        assertEquals(2, result.size());

        // Verify first genre values
        Genre first = result.get(0);
        assertEquals(10L, first.getId());
        assertEquals("Family", first.getName());

        // Verify second genre values
        Genre second = result.get(1);
        assertEquals(2L, second.getId());
        assertEquals("Action", second.getName());
    }

    @Test
    void getAllGenresHasNoDuplicateIds() {
        // Arrange
        List<Genre> mockGenres = List.of(
                new Genre(10L, "Family"),
                new Genre(2L, "Action"),
                new Genre(5L, "Drama")
        );
        when(movieRepository.findAllGenres()).thenReturn(mockGenres);

        // Act
        List<Genre> result = genreService.getAllGenres();

        // Assert — no two genres share the same id
        Set<String> seenIds = new HashSet<>();
        for (Genre g : result) {
            String id = String.valueOf(g.getId());
            assertTrue(seenIds.add(id), "Duplicate genre id found: " + id);
        }
    }
}