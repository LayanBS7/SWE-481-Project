package com.swe481.backend.service.serviceImp;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.swe481.backend.Dto.Genre;
import com.swe481.backend.Dto.Repo.MovieRepository;
import com.swe481.backend.service.serviceInterface.GenreService;

@Service
public class GenreServiceImpl implements GenreService {

    private final MovieRepository movieRepository;

    public GenreServiceImpl(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }
    /**
     * Get all genres
     *
     * Logic:
     * - No input required
     *
     * 1) Return list of all genres
     *
     * @return [
     *         { "id": 1, "name": "Action"  },
     *         { "id": 6, "name": "Comedy"  },
     *         { "id": 9, "name": "Drama"   },
     *         { "id": 18, "name": "Romance" }
     *         ]
     */
    @Override
    @Cacheable(value = "genres")
    public List<Genre> getAllGenres() {
        System.out.println("[CACHE MISS] getAllGenres - hitting database");
        return movieRepository.findAllGenres();
    }
}