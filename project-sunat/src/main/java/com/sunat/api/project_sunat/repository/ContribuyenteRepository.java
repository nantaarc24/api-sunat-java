package com.sunat.api.project_sunat.repository;

import com.sunat.api.project_sunat.model.Contribuyente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio para la gestión de persistencia de la entidad Contribuyente.
 * Aplica el patrón Data Access Object (DAO) mediante Spring Data JPA.
 */
@Repository
public interface ContribuyenteRepository extends JpaRepository<Contribuyente, UUID> {

    /**
     * Busca un contribuyente por su número de documento (RUC/DNI).
     *
     * @param numeroDocumento El número identificador ante SUNAT.
     * @return Un Optional que contiene el contribuyente si existe.
     */
    Optional<Contribuyente> findByNumeroDocumento(String numeroDocumento);

    /**
     * Verifica si ya existe un registro con el documento dado.
     *
     * @param numeroDocumento El número a verificar.
     * @return true si el documento ya está registrado.
     */
    boolean existsByNumeroDocumento(String numeroDocumento);
}
