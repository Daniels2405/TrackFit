package com.TrackFit.repository;

import com.TrackFit.domain.Constante;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConstanteRepository extends JpaRepository<Constante, Integer> {

    public Optional<Constante> findByAtributo(String atributo);

    public boolean existsByAtributo(String atributo);

    public boolean existsByAtributoAndIdConstanteNot(String atributo, Integer idConstante);
}
