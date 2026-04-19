package com.efe.fragranceengine.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreatePerfumeRequest(
        @NotBlank(message = "Perfume name cannot be blank")
        String name,

        @NotBlank(message = "Brand name cannot be blank")
        String brand,

        @NotEmpty(message = "Perfume must have at least one note")
        @Size(max = 20, message = "Perfume cannot have more than 20 notes")
        List<String> notes
) {}