package com.cms.controller;

import com.cms.repository.CityRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reference")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReferenceController {

    private final CityRepository cityRepository;

    @GetMapping("/cities")
    public ResponseEntity<List<CityDto>> getCities() {
        List<CityDto> cities = cityRepository.findAllWithCountry().stream()
                .map(c -> new CityDto(c.getId(), c.getName(), c.getCountry().getId(), c.getCountry().getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(cities);
    }

    @Data
    @AllArgsConstructor
    public static class CityDto {
        private Long id;
        private String name;
        private Long countryId;
        private String countryName;
    }
}
