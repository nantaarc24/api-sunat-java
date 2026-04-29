package com.sunat.api.project_sunat.service;

import com.sunat.api.project_sunat.model.Contribuyente;

import java.util.Optional;

/**
 * Contrato para la gestión de consultas de contribuyentes.
 * Define las operaciones permitidas para interactuar con los datos de SUNAT.
 */
public interface IContribuyenteService {
    /**
     * Obtiene los datos de un contribuyente, buscando primero en local
     * y luego en el servicio externo si es necesario.
     *
     * @param documento Número de RUC o DNI.
     * @return El contribuyente encontrado u Optional vacío.
     */
    Optional<Contribuyente> obtenerPorDocumento(String documento);
}
