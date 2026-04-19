package com.efe.fragranceengine.controller;

import com.efe.fragranceengine.dto.NoteDTO;
import com.efe.fragranceengine.service.NoteService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public List<NoteDTO> getAllNotes() {
        return noteService.getAllNotes();
    }

    @GetMapping("/{name}")
    public NoteDTO getNoteByName(@PathVariable String name) {
        return noteService.getNoteByName(name);
    }

    @PostMapping
    public ResponseEntity<NoteDTO> createNote(@NotBlank(message = "Note name cannot be blank") @RequestBody String name) {
        NoteDTO created = noteService.createNote(name);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> deleteNote(@PathVariable String name) {
        noteService.deleteNote(name);
        return ResponseEntity.noContent().build();
    }
}