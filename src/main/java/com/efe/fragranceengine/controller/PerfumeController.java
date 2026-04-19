package com.efe.fragranceengine.controller;

import com.efe.fragranceengine.dto.CreatePerfumeRequest;
import com.efe.fragranceengine.dto.PerfumeDTO;
import com.efe.fragranceengine.service.PerfumeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/perfumes")
public class PerfumeController {

    private final PerfumeService perfumeService; // ✅ service, not repo

    public PerfumeController(PerfumeService perfumeService) {
        this.perfumeService = perfumeService;
    }

    @GetMapping
    public List<PerfumeDTO> getAllPerfumes() {
        return perfumeService.getAllPerfumes();
    }

    @GetMapping("/similar")
    public List<PerfumeDTO> getSimilarPerfumes(
            @RequestParam String name,
            @RequestParam(defaultValue = "3") int limit) {
        return perfumeService.getSimilarPerfumes(name, limit);
    }

    @PostMapping
    public ResponseEntity<PerfumeDTO> createPerfume(@Valid @RequestBody CreatePerfumeRequest request) {
        PerfumeDTO created = perfumeService.createPerfume(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> deletePerfume(@PathVariable String name) {
        perfumeService.deletePerfume(name);
        return ResponseEntity.noContent().build();
    }
}


