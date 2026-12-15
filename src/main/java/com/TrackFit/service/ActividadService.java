/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrackFit.service;

import com.TrackFit.domain.Actividad;
import com.TrackFit.repository.ActividadRepository;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

//Clase encargada de gestionar las actividades del gimnasio
@Slf4j
@Service
@RequiredArgsConstructor
public class ActividadService {

    //Repositorio que permite acceder a la tabla actividad
    private final ActividadRepository actividadRepository;
    private final FirebaseStorageService firebaseStorageService;

    //Método que obtiene todas las actividades registradas
    @Transactional(readOnly = true)
    public List<Actividad> getActividades() {
        return actividadRepository.findAll();
    }

    //Método que busca una actividad por su identificador
    @Transactional(readOnly = true)
    public Actividad getActividad(Integer idActividad) {
        return actividadRepository.findById(idActividad).orElse(null);
    }

    //Método que guarda una actividad y verifica que no esté repetida
    @Transactional
    public Actividad save(Actividad actividad) {
        return save(actividad, null);
    }

    @Transactional
    public Actividad save(Actividad actividad, MultipartFile imagenFile) {

        //Verifica que el nombre no esté vacío
        if (actividad.getNombre() == null
                || actividad.getNombre().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "actividad.error.nombre.obligatorio");
        }

        //Elimina los espacios al inicio y al final del nombre
        String nombre = actividad.getNombre().trim();
        actividad.setNombre(nombre);

        //Verifica si ya existe una actividad con ese nombre
        if (actividadRepository.existsByNombreIgnoreCase(nombre)) {

            throw new IllegalArgumentException(
                    "actividad.error.nombre.existe");
        }

        //Guarda la nueva actividad en la base de datos
        Actividad guardada = actividadRepository.save(actividad);

        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                String rutaImagen = firebaseStorageService.uploadImage(
                        imagenFile, "actividad", guardada.getIdActividad());
                guardada.setRutaImagen(rutaImagen);
                guardada = actividadRepository.save(guardada);
            } catch (IOException e) {
                log.error("No fue posible almacenar la imagen de la actividad {}", guardada.getIdActividad(), e);
                throw new IllegalStateException("imagen.error.subida", e);
            }
        }

        return guardada;
    }

}
