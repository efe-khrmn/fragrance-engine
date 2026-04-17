package com.efe.fragranceengine.repository;

import com.efe.fragranceengine.model.Note;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface NoteRepository extends Neo4jRepository<Note, Long> {
    // Spring Data'nın büyüsü: Sadece metodun adını yazıyoruz,
    // arka plandaki arama Cypher kodunu Spring kendi yazıyor!
    Optional<Note> findByName(String name);
}