package com.TrackFit.domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad para la gestión dinámica de banners y promociones del gimnasio.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "promocion")
public class Promocion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_promocion")
    private Integer idPromocion;

    @Column(name = "titulo", nullable = false, length = 100)
    @NotBlank(message = "El título de la promoción es obligatorio")
    @Size(max = 100)
    private String titulo;

    @Column(name = "descripcion", length = 255)
    @Size(max = 255)
    private String descripcion;

    @Column(name = "ruta_imagen", nullable = false, length = 1024)
    private String rutaImagen;

    @Column(name = "enlace_destino", length = 255)
    @Size(max = 255)
    private String enlaceDestino;

    @Column(name = "fecha_inicio")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaFin;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_modificacion", insertable = false, updatable = false)
    private LocalDateTime fechaModificacion;

    /**
     * Indica si la promoción está activa y dentro del rango de fechas vigente hoy.
     */
    @Transient
    public boolean isVigenteHoy() {
        if (!activo) {
            return false;
        }
        LocalDate hoy = LocalDate.now();
        boolean inicioValido = (fechaInicio == null || !hoy.isBefore(fechaInicio));
        boolean finValido = (fechaFin == null || !hoy.isAfter(fechaFin));
        return inicioValido && finValido;
    }
}
