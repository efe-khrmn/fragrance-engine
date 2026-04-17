package com.efe.fragranceengine.model;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

@Node("Perfume") // Tells Neo4j this class represents a Graph Node
@Data // Lombok automatically creates our getters, setters, and constructors
public class Perfume {

    @Id
    @GeneratedValue
    private Long id;

    @Property("name")
    private String name;

    @Property("brand")
    private String brand;

    // This is the placeholder for our AI logic later!
    // It will hold the massive array of numbers that represents the "vibe".
    @Property("vibe_vector")
    private double[] vibeVector;


    @org.springframework.data.neo4j.core.schema.Relationship(type = "HAS_NOTE", direction = org.springframework.data.neo4j.core.schema.Relationship.Direction.OUTGOING)
    private java.util.Set<Note> notes = new java.util.HashSet<>();
}