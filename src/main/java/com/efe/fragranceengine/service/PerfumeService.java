package com.efe.fragranceengine.service;

import com.efe.fragranceengine.model.Perfume;
import com.efe.fragranceengine.repository.PerfumeRepository;
import org.springframework.stereotype.Service;

@Service
public class PerfumeService {

    private final PerfumeRepository perfumeRepository;

    public PerfumeService(PerfumeRepository perfumeRepository) {
        this.perfumeRepository = perfumeRepository;
    }

    public Perfume savePerfume(Perfume perfume) {
        return perfumeRepository.save(perfume);
    }
}