package com.swe481.backend.service.serviceImp;

import com.swe481.backend.Dto.Movie;
import com.swe481.backend.Dto.Star;
import com.swe481.backend.Dto.Repo.StarRepository;

import com.swe481.backend.service.serviceInterface.StarService;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
// Declared as a java bean created by SB, Whenever the Interface is called this
// object is created(easy to change Impl later), so we don't call it in
// controller
public class StarServiceImpl implements StarService {

    private final StarRepository starRepository;

    public StarServiceImpl(StarRepository starRepository) {
        this.starRepository = starRepository;
    }

    /**
     * Get star by ID
     *
     * Logic:
     * - Receives: starId (String)
     *
     * 1) Validate starId is not null or blank → return null if invalid
     * 2) Return star or null if not found
     *
     * @param starId "nm0591555"
     *
     * @return {
     *         "id": "nm0591555",
     *         "name": "Lorenzo Minoli",
     *         "birthYear": 1950
     *         }
     */
    @Override
    @Cacheable(value = "starById", key = "#starId")
    public Star getStar(String starId) {
        System.out.println("[CACHE MISS] getStar - starId: " + starId);
        if (starId == null || starId.isBlank())
            return null;
        return starRepository.findById(starId);
    }

    /**
     * Get all movies a star has appeared in
     *
     * Logic:
     * - Receives: starId (String)
     *
     * 1) Validate starId is not null or blank → return null if invalid
     * 2) Return list of movies or empty list if star has no movies
     *
     * @param starId "nm0591555"
     *
     * @return [
     *         {
     *           "id": "tt0400548",
     *           "title": "An Italian Affair",
     *           "year": 2003,
     *           "director": "Lorenzo Minoli",
     *           "rating": 0.0,
     *           "genres": [],
     *           "stars": []
     *         }
     *         ]
     */
    @Override
    @Cacheable(value = "starMovies", key = "#starId")
    public List<Movie> getStarMovies(String starId) {
        System.out.println("[CACHE MISS] getStarMovies - starId: " + starId);
        if (starId == null || starId.isBlank())
            return null;
        return starRepository.findMoviesByStarId(starId);
    }
}
