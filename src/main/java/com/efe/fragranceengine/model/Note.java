package com.efe.fragranceengine.model;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

@Node("Note") // Bu artık yepyeni bir veritabanı düğümü!
@Data
public class Note {

    @Id
    @GeneratedValue
    private Long id;

    @Property("name")
    private String name; // Örn: "Vanilla", "Bergamot", "Oud"
}