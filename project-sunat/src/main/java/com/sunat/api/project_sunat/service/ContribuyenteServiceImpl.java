package com.sunat.api.project_sunat.service;


import com.sunat.api.project_sunat.dto.SunatResponseDTO;
import com.sunat.api.project_sunat.model.Contribuyente;
import com.sunat.api.project_sunat.repository.ContribuyenteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Implementación de la lógica de negocio para contribuyentes.
 * Aplica Clean Code mediante separación de responsabilidades y logging.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContribuyenteServiceImpl implements IContribuyenteService{

    private final ContribuyenteRepository repository;
    private final ISunatClient sunatClient;

    @Override
    @Transactional(readOnly = true)
    public Optional<Contribuyente> obtenerPorDocumento(String documento) {
        log.info("Iniciando búsqueda de contribuyente con documento: {}", documento);

        // 1. Intentar obtener desde la base de datos local
        return repository.findByNumeroDocumento(documento)
                .map(existing -> {
                    log.info("Datos obtenidos de la DB local para: {}", documento);
                    return existing;
                })
                .or(() -> consultarYGuardarExterno(documento));
    }

    /**
     * Proceso interno para consultar a la API externa y persistir los datos.
     * Cumple con SRP (Single Responsibility Principle).
     */
    private Optional<Contribuyente> consultarYGuardarExterno(String documento) {
        log.info("Documento no encontrado en local. Consultando API externa...");
        return sunatClient.consultarSunat(documento)
                .map(dto -> {
                    Contribuyente nuevo = mapearDtoAEntidad(dto);
                    log.info("Guardando nuevo contribuyente en la base de datos.");
                    return repository.save(nuevo);
                });
    }

    /**
     * Mapea la respuesta del DTO a la Entidad persistente.
     * Clean Code: Mantiene la lógica de transformación aislada.
     */
    private Contribuyente mapearDtoAEntidad(SunatResponseDTO dto) {
        Contribuyente entidad = new Contribuyente();
        entidad.setNumeroDocumento(dto.getRuc());
        entidad.setNombreRazonSocial(dto.getRazonSocial());
        entidad.setEstado(dto.getEstado());
        entidad.setCondicion(dto.getCondicion());
        entidad.setDireccion(dto.getDireccion());
        entidad.setUbigeo(dto.getUbigeo());
        return  entidad;
    }
}
