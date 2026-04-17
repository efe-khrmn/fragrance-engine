package com.efe.fragranceengine.dto;

import java.util.List;

// Records are immutable data carriers in modern Java
public record PerfumeDTO(
        Long id,
        String name,
        String brand,
        List<String> notes,
        double[] vibeVector
) {}