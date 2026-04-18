package com.efe.fragranceengine.dto;

import java.util.List;

public record CreatePerfumeRequest(
        String name,
        String brand,
        List<String> notes
) {}