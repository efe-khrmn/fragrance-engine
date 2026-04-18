package com.efe.fragranceengine.service;

import com.efe.fragranceengine.dto.CreatePerfumeRequest;
import com.efe.fragranceengine.dto.PerfumeDTO;
import com.efe.fragranceengine.exception.DuplicateResourceException;
import com.efe.fragranceengine.exception.ResourceNotFoundException;
import com.efe.fragranceengine.model.Note;
import com.efe.fragranceengine.model.Perfume;
import com.efe.fragranceengine.repository.NoteRepository;
import com.efe.fragranceengine.repository.PerfumeRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PerfumeService {

    private final PerfumeRepository perfumeRepository;
    private final NoteRepository noteRepository;

    public PerfumeService(PerfumeRepository perfumeRepository, NoteRepository noteRepository) {
        this.perfumeRepository = perfumeRepository;
        this.noteRepository = noteRepository;
    }
    public Perfume savePerfume(Perfume perfume) {
        return perfumeRepository.save(perfume);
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
                noteNames
        );
    }

    public PerfumeDTO createPerfume(CreatePerfumeRequest request) {
        // Check if perfume already exists
        perfumeRepository.findByName(request.name())
                .ifPresent(p -> {
                    throw new DuplicateResourceException("Perfume already exists: " + request.name());
                });

        Perfume perfume = new Perfume();
        perfume.setName(request.name());
        perfume.setBrand(request.brand());

        // Same note logic as the seeder
        for (String noteName : request.notes()) {
            Note note = noteRepository.findByName(noteName)
                    .orElseGet(() -> {
                        Note newNote = new Note();
                        newNote.setName(noteName);
                        return noteRepository.save(newNote);
                    });
            perfume.getNotes().add(note);
        }

        Perfume saved = perfumeRepository.save(perfume);
        return convertToDTO(saved);
    }
}