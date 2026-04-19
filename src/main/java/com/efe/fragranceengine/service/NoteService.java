package com.efe.fragranceengine.service;

import com.efe.fragranceengine.dto.NoteDTO;
import com.efe.fragranceengine.exception.DuplicateResourceException;
import com.efe.fragranceengine.exception.ResourceNotFoundException;
import com.efe.fragranceengine.model.Note;
import com.efe.fragranceengine.repository.NoteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public List<NoteDTO> getAllNotes() {
        return noteRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public NoteDTO getNoteByName(String name) {
        return noteRepository.findByName(name)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found: " + name));
    }

    public NoteDTO createNote(String name) {
        noteRepository.findByName(name)
                .ifPresent(n -> {
                    throw new DuplicateResourceException("Note already exists: " + name);
                });

        Note note = new Note();
        note.setName(name);
        return convertToDTO(noteRepository.save(note));
    }

    public void deleteNote(String name) {
        Note note = noteRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found: " + name));
        noteRepository.delete(note);
    }

    private NoteDTO convertToDTO(Note note) {
        return new NoteDTO(note.getId(), note.getName());
    }
}