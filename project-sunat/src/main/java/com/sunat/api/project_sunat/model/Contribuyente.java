package com.sunat.api.project_sunat.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad que representa a un Contribuyente en el sistema.
 * <p>
 * Esta clase mapea los datos provenientes de la SUNAT, incluyendo
 * información de identificación, estado tributario y localización.
 * </p>
 *
 * @author Fernando Tapia
 * @version 1.0
 */
@Entity
@Table(name = "contribuyentes")
@Data
public class Contribuyente {

    /**
     * Identificador único del contribuyente (UUID).
     * Se genera automáticamente mediante la estrategia definida por el proveedor JPA.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id_contribuyente;

    /**
     * Número de documento (RUC) del contribuyente.
     * Es obligatorio, único y debe tener una longitud de 11 caracteres.
     */
    @Column(name = "numero_documento", unique = true, nullable = false, length = 11)
    private String numeroDocumento;

    /** Nombre completo o razón social registrada en SUNAT. */
    @Column(name = "nombre_razon_social", nullable = false)
    private String nombreRazonSocial;

    /** Estado del contribuyente (Ej: ACTIVO, BAJA DEFINITIVA). */
    private String estado;

    /** Condición del domicilio (Ej: HABIDO, NO HABIDO). */
    private String condicion;

    /** Dirección fiscal completa del contribuyente. */
    private String direccion;

    /** Código de ubicación geográfica (Distrito, Provincia, Departamento). */
    private String ubigeo;

    /** Fecha y hora del último cambio realizado en el registro. */
    @Column(name = "ultima_actualizacion")
    private LocalDateTime ultimaActualizacion;

    /**
     * Hook de ciclo de vida de JPA.
     * Asigna la fecha y hora actual del sistema justo antes de
     * persistir (crear) o actualizar el registro en la base de datos.
     */
    @PrePersist
    @PreUpdate
    public void prePersist(){
        this.ultimaActualizacion = LocalDateTime.now();
    }
}
