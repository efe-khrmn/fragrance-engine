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


import java.util.List;
import java.util.stream.Collectors;

@Service
public class PerfumeService {

    private final PerfumeRepository perfumeRepository;
    private final NoteRepository noteRepository;
    private final EmbeddingService embeddingService;

    public PerfumeService(PerfumeRepository perfumeRepository, NoteRepository noteRepository, EmbeddingService embeddingService) {
        this.perfumeRepository = perfumeRepository;
        this.noteRepository = noteRepository;
        this.embeddingService = embeddingService;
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

    public List<PerfumeDTO> getSimilarPerfumes(String name, int limit) {
        perfumeRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Perfume not found: " + name));

        return perfumeRepository.findSimilarPerfumeNames(name, limit)
                .stream()
                .map(perfumeName -> perfumeRepository.findByName(perfumeName)
                        .map(this::convertToDTO)
                        .orElseThrow())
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
        perfumeRepository.findByName(request.name())
                .ifPresent(p -> {
                    throw new DuplicateResourceException("Perfume already exists: " + request.name());
                });

        List<String> normalizedNotes = request.notes().stream()
                .map(n -> n.trim().toLowerCase())
                .distinct()
                .collect(Collectors.toList());

        Perfume perfume = new Perfume();
        perfume.setName(request.name());
        perfume.setBrand(request.brand());

        for (String noteName : normalizedNotes) {
            Note note = noteRepository.findByName(noteName)
                    .orElseGet(() -> {
                        Note newNote = new Note();
                        newNote.setName(noteName);
                        return noteRepository.save(newNote);
                    });
            perfume.getNotes().add(note);
        }

        double[] vector = embeddingService.generateVibeVector(
                request.name(),
                request.brand(),
                request.notes()
        );
        perfume.setVibeVector(vector);

        Perfume saved = perfumeRepository.save(perfume);
        return convertToDTO(saved);
    }
    public void deletePerfume(String name) {
        Perfume perfume = perfumeRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Perfume not found: " + name));
        perfumeRepository.delete(perfume);
    }
}