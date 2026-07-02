package com.efe.fragranceengine.service;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public double[] generateVibeVector(String perfumeName, String brand, List<String> notes) {
        String description = buildDescription(perfumeName, brand, notes);
        String notesDescription = buildNotesDescription(notes);
        float[] floatVector = embeddingModel.embed(notesDescription);
        return toDoubleArray(floatVector);
    }

    private String buildDescription(String perfumeName, String brand, List<String> notes) {
        return String.format(
                "Fragrance: %s by %s. Scent notes: %s",
                perfumeName,
                brand,
                String.join(", ", notes)
        );
    }

    private String buildNotesDescription(List<String> notes) {
        List<String> sorted = new ArrayList<>(notes);
        Collections.sort(sorted);
        return "Fragrance notes: " + String.join(", ", sorted);
    }

    private double[] toDoubleArray(float[] floats) {
        double[] doubles = new double[floats.length];
        for (int i = 0; i < floats.length; i++) {
            doubles[i] = floats[i];
        }
        return doubles;
    }
}