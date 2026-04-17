package com.efe.fragranceengine.controller;

import com.efe.fragranceengine.dto.PerfumeDTO;
import com.efe.fragranceengine.exception.ResourceNotFoundException;
import com.efe.fragranceengine.model.Note;
import com.efe.fragranceengine.model.Perfume;
import com.efe.fragranceengine.repository.PerfumeRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/perfumes")
public class PerfumeController {

    private final PerfumeRepository perfumeRepository;

    public PerfumeController(PerfumeRepository perfumeRepository) {
        this.perfumeRepository = perfumeRepository;
    }

    @GetMapping
    public List<PerfumeDTO> getAllPerfumes() {
        return perfumeRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/similar")
    public List<PerfumeDTO> getSimilarPerfumes(
            @RequestParam String name,
            @RequestParam(defaultValue = "3") int limit) {

        // 1. Check if the target perfume actually exists first!
        perfumeRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Perfume not found in database: " + name));

        // 2. Perform the Vector Search and convert results to safe DTOs
        return perfumeRepository.findSimilarPerfumes(name, limit)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Helper method to translate Database Model -> Safe DTO
    private PerfumeDTO convertToDTO(Perfume perfume) {
        List<String> noteNames = perfume.getNotes().stream()
                .map(Note::getName)
                .collect(Collectors.toList());

        return new PerfumeDTO(
                perfume.getId(),
                perfume.getName(),
                perfume.getBrand(),
                noteNames,
                perfume.getVibeVector()
        );
    }
}