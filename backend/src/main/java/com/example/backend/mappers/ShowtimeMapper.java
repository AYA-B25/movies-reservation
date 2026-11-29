package com.example.backend.mappers;

import com.example.backend.dtos.ShowtimeResponse;
import com.example.backend.entities.Showtime;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ShowtimeMapper {

    @Mapping(source = "theater.name", target = "theaterName")
    ShowtimeResponse toResponse(Showtime showtime);

    List<ShowtimeResponse> toResponseList(List<Showtime> showtimeList);

}
