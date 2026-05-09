package com.swe481.backend.controller;
import com.swe481.backend.Dto.Movie;
import com.swe481.backend.Dto.Star;
import com.swe481.backend.security.SessionValidator;
import com.swe481.backend.service.serviceInterface.StarService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class StarController {

    private final StarService starService;

    public StarController(StarService starService) {
        this.starService = starService;
    }

    @GetMapping("/stars/{starId}")
    public ResponseEntity<Star> getStar(
            @PathVariable String starId,
            HttpServletRequest request
    ) {

        if (SessionValidator.isUnauthorized(request)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(starService.getStar(starId));
    }

    @GetMapping("/stars/{starId}/movies")
    public ResponseEntity<List<Movie>> getStarMovies(
            @PathVariable String starId,
            HttpServletRequest request
    ){

        if (SessionValidator.isUnauthorized(request)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(starService.getStarMovies(starId));
     }
}