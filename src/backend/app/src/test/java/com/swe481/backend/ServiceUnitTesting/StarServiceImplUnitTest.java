package com.swe481.backend.ServiceUnitTesting;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.swe481.backend.Dto.Movie;
import com.swe481.backend.Dto.Star;
import com.swe481.backend.Dto.Repo.StarRepository;
import com.swe481.backend.service.serviceImp.StarServiceImpl;
import com.swe481.backend.service.serviceInterface.StarService;

import java.util.List;

import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 
 * Unit tests for StarServiceImpl
 *
 * NOTE:
 * * Current implementation returns empty/fixed data.
 * * These tests verify the current behavior until real DB logic is added.
 * * Tests may be updated in Phase 4 when implementation becomes dynamic.
 */
@ExtendWith(MockitoExtension.class)
public class StarServiceImplUnitTest {
  @Mock
  private StarRepository mockRepo;
  private StarService starService;

  @BeforeEach
  void setUp() {
    starService = new StarServiceImpl(mockRepo);
  }
    @Test
    void getStar_nullStarId_returnsNull() {
        // Act — null starId
        Star result = starService.getStar(null);

        // Assert — service returns null without calling repository
        assertNull(result);
    }

    @Test
    void getStar_blankStarId_returnsNull() {
        // Act — blank starId
        Star result = starService.getStar("   ");

        // Assert — service returns null without calling repository
        assertNull(result);
    }
    

  @Test
  void getStarReturnsNonNullObject() {
    // Arrange — mock repository to return a star
    Mockito.when(mockRepo.findById("nm1651765"))
        .thenReturn(new Star("nm1651765", "Gregory Bayne", 1973));
    
    // Act
    Star result = starService.getStar("nm1651765");

    // Assert — star is not null
    assertNotNull(result);

    // Verify correct values
    assertEquals("nm1651765", result.getId());
    assertEquals("Gregory Bayne", result.getName());
    assertEquals(1973, result.getBirthYear());
  }

    @Test
    void getStar_starNotFound_returnsNull() {
        // Arrange — repository returns null (star not found)
        Mockito.when(mockRepo.findById("nm9999999"))
                .thenReturn(null);

        // Act
        Star result = starService.getStar("nm9999999");

        // Assert — service returns null when star not found
        assertNull(result);
    }

    @Test
    void getStarMovies_nullStarId_returnsNull() {
        // Act — null starId
        List<Movie> result = starService.getStarMovies(null);

        // Assert — service returns null without calling repository
        assertNull(result);
    }

    @Test
    void getStarMovies_blankStarId_returnsNull() {
        // Act — blank starId
        List<Movie> result = starService.getStarMovies("   ");

        // Assert — service returns null without calling repository
        assertNull(result);
    }

  @Test
  void getStarMovies_validStarId_returnsMovieList() {
    // Arrange — mock repository to return movies
    Mockito.when(mockRepo.findMoviesByStarId("nm1651765"))
        .thenReturn(List.of(new Movie("tt0395796", "Trudell", 2005, "Heather Rae", 6.3, null, null)));
    
    // Act
    List<Movie> result = starService.getStarMovies("nm1651765");
    
    // Assert — list is not null and not empty
    assertNotNull(result);
    assertFalse(result.isEmpty());
    assertEquals(1, result.size());

    // Verify correct movie values   
    assertEquals("tt0395796", result.get(0).getId());
    assertEquals("Trudell", result.get(0).getTitle());
    assertEquals(2005, result.get(0).getYear());
    assertEquals("Heather Rae", result.get(0).getDirector());
    assertNotNull(result);
  }

}
