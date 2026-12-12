package com.TrackFit.service;

import com.TrackFit.domain.Ruta;
import com.TrackFit.repository.RutaRepository;

import lombok.RequiredArgsConstructor;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor 
public class RutaService {
    
    private final RutaRepository rutaRepository;
    
    @Transactional(readOnly=true)
    public List<Ruta> getRutas() {
        return rutaRepository.findAllByOrderByRequiereRolAsc();
    }
    
}
