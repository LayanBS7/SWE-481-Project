package com.swe481.backend.controller;
import com.swe481.backend.Dto.Genre;
import com.swe481.backend.security.SessionValidator;
import com.swe481.backend.service.serviceInterface.GenreService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api")
public class GenreController {

    // We call the interface, on run it will be injected with GenreServiceImpl
    private final GenreService genreService;

    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }

    @GetMapping("/genres")
    public ResponseEntity<List<Genre>> getAllGenres(
            HttpServletRequest request) {

        if (SessionValidator.isUnauthorized(request)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(genreService.getAllGenres());

    }

}