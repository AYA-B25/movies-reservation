package com.example.backend.mappers;


import com.example.backend.dtos.MovieDetailsResponse;
import com.example.backend.dtos.MovieResponse;
import com.example.backend.entities.Genre;
import com.example.backend.entities.Movie;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MovieMapper {

    MovieResponse toResponse(Movie movie);

    MovieDetailsResponse toDetailsResponse(Movie movie);

    List<MovieResponse> toResponseList(List<Movie> moviesList);

    default String toGenreName(Genre genre) {
        return genre.getName();
    }
}
