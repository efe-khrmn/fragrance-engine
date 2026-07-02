package com.efe.fragranceengine.repository;

import com.efe.fragranceengine.model.Perfume;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional; // Make sure this import is here

@Repository
public interface PerfumeRepository extends Neo4jRepository<Perfume, Long> {

    // 1. Add this line. It allows the Controller to check if a perfume exists.
    Optional<Perfume> findByName(String name);

    // 2. Your existing AI Vector Search query
    @Query("MATCH (target:Perfume {name: $perfumeName}) " +
            "MATCH (other:Perfume) WHERE target <> other AND other.vibe_vector IS NOT NULL " +
            "WITH other, vector.similarity.cosine(target.vibe_vector, other.vibe_vector) AS similarity " +
            "ORDER BY similarity DESC " +
            "LIMIT $limit " +
            "RETURN other.name as name")
    List<String> findSimilarPerfumeNames(@Param("perfumeName") String perfumeName,@Param("limit")  int limit);
}