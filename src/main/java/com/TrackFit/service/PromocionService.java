package com.TrackFit.service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.TrackFit.domain.Promocion;
import com.TrackFit.repository.PromocionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio para la gestión de promociones y banners dinámicos con almacenamiento en Firebase Storage.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromocionService {

    private final PromocionRepository promocionRepository;
    private final FirebaseStorageService firebaseStorageService;

    @Transactional(readOnly = true)
    public List<Promocion> getPromociones() {
        return promocionRepository.findAllByOrderByIdPromocionDesc();
    }

    @Transactional(readOnly = true)
    public List<Promocion> getPromocionesVigentes() {
        return promocionRepository.findVigentes(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public Optional<Promocion> getPromocion(Integer idPromocion) {
        return promocionRepository.findById(idPromocion);
    }

    /**
     * Crea o actualiza una promoción y sube su imagen a Firebase Storage cuando se adjunta un archivo.
     */
    @Transactional
    public Promocion save(Promocion promocionForm, MultipartFile imagenFile) {
        if (promocionForm.getTitulo() == null || promocionForm.getTitulo().isBlank()) {
            throw new IllegalArgumentException("promocion.error.titulo.obligatorio");
        }
        if (promocionForm.getFechaInicio() != null
                && promocionForm.getFechaFin() != null
                && promocionForm.getFechaFin().isBefore(promocionForm.getFechaInicio())) {
            throw new IllegalArgumentException("promocion.error.fechas");
        }

        boolean tieneArchivoNuevo = imagenFile != null && !imagenFile.isEmpty();

        Promocion persistida = promocionForm.getIdPromocion() != null
                ? promocionRepository.findById(promocionForm.getIdPromocion())
                        .orElseThrow(() -> new IllegalArgumentException("promocion.error.no.existe"))
                : new Promocion();

        persistida.setTitulo(promocionForm.getTitulo().trim());
        persistida.setDescripcion(limpiarTexto(promocionForm.getDescripcion()));
        persistida.setEnlaceDestino(limpiarTexto(promocionForm.getEnlaceDestino()));
        persistida.setFechaInicio(promocionForm.getFechaInicio());
        persistida.setFechaFin(promocionForm.getFechaFin());
        persistida.setActivo(promocionForm.isActivo());

        if (promocionForm.getRutaImagen() != null && !promocionForm.getRutaImagen().isBlank()) {
            persistida.setRutaImagen(promocionForm.getRutaImagen().trim());
        }

        boolean tieneRutaExistente = persistida.getRutaImagen() != null && !persistida.getRutaImagen().isBlank();
        if (!tieneArchivoNuevo && !tieneRutaExistente) {
            throw new IllegalArgumentException("promocion.error.imagen.obligatoria");
        }

        // La columna ruta_imagen es NOT NULL: si es nueva con archivo, se asigna un valor temporal antes de subir a Firebase.
        if (!tieneRutaExistente && tieneArchivoNuevo) {
            persistida.setRutaImagen("pendiente");
        }

        Promocion guardada = promocionRepository.saveAndFlush(persistida);

        if (tieneArchivoNuevo) {
            try {
                String rutaImagen = firebaseStorageService.uploadImage(
                        imagenFile, "promocion", guardada.getIdPromocion());
                guardada.setRutaImagen(rutaImagen);
                guardada = promocionRepository.save(guardada);
            } catch (IOException e) {
                log.error("No fue posible almacenar la imagen de la promoción {}", guardada.getIdPromocion(), e);
                throw new IllegalStateException("imagen.error.subida", e);
            }
        }

        return guardada;
    }

    @Transactional
    public void cambiarEstado(Integer idPromocion) {
        promocionRepository.findById(idPromocion).ifPresent(promocion -> {
            promocion.setActivo(!promocion.isActivo());
            promocionRepository.save(promocion);
        });
    }

    @Transactional
    public void delete(Integer idPromocion) {
        if (!promocionRepository.existsById(idPromocion)) {
            throw new IllegalArgumentException("promocion.error.no.existe");
        }
        promocionRepository.deleteById(idPromocion);
        promocionRepository.flush();
    }

    private String limpiarTexto(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
