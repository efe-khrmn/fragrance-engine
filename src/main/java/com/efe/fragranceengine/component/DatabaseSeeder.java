package com.efe.fragranceengine.component;

import com.efe.fragranceengine.model.Note;
import com.efe.fragranceengine.model.Perfume;
import com.efe.fragranceengine.repository.NoteRepository;
import com.efe.fragranceengine.repository.PerfumeRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component // This annotation tells Spring to "load this class into memory when the application starts."
public class DatabaseSeeder implements CommandLineRunner {

    private final PerfumeRepository perfumeRepository;
    private final NoteRepository noteRepository;
    private final ObjectMapper objectMapper; // Our JSON reader

    public DatabaseSeeder(PerfumeRepository perfumeRepository, NoteRepository noteRepository, ObjectMapper objectMapper) {
        this.perfumeRepository = perfumeRepository;
        this.noteRepository = noteRepository;
        this.objectMapper = objectMapper;
    }

    // A modern Java data carrier (Record) to temporarily hold the data from JSON
    record PerfumeSeed(String name, String brand, List<String> notes, double[] vibeVector) {}

    @Override
    public void run(String... args) throws Exception {
        // If there are already perfumes in the database (added previously), skip seeding
        if (perfumeRepository.count() > 1) {
            System.out.println("🤖 [SEEDER] Database is already populated, skipping JSON reading...");
            return;
        }

        System.out.println("🤖 [SEEDER] Initial setup detected. Reading JSON and building the Graph...");

        // Read the JSON file
        try (InputStream inputStream = getClass().getResourceAsStream("/perfumes.json")) {
            List<PerfumeSeed> seeds = objectMapper.readValue(inputStream, new TypeReference<>() {});

            for (PerfumeSeed seed : seeds) {
                Perfume perfume = new Perfume();
                perfume.setName(seed.name());
                perfume.setBrand(seed.brand());
                perfume.setVibeVector(seed.vibeVector());

                // Process the notes
                for (String noteName : seed.notes()) {
                    // Graph Logic: If the note exists in the database, fetch it; otherwise, create a new one and save it
                    Note note = noteRepository.findByName(noteName)
                            .orElseGet(() -> {
                                Note newNote = new Note();
                                newNote.setName(noteName);
                                return noteRepository.save(newNote);
                            });

                    // Add the note to the perfume's list (creates the HAS_NOTE relationship)
                    perfume.getNotes().add(note);
                }
                // Save the perfume along with all its relationships
                perfumeRepository.save(perfume);
            }
            System.out.println("✅ [SEEDER] Seeding Complete! " + seeds.size() + " perfumes added to the graph.");
        }
    }
}