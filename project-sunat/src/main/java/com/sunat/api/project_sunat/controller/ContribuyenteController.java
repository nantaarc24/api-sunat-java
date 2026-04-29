package com.sunat.api.project_sunat.controller;

import com.sunat.api.project_sunat.model.Contribuyente;
import com.sunat.api.project_sunat.service.IContribuyenteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para la exposición de datos de contribuyentes.
 * Cumple con los principios de Clean Code y estandares REST.
 */
@RestController
@RequestMapping("/api/v1/contribuyentes")
@RequiredArgsConstructor
@Slf4j
public class ContribuyenteController {

    private final IContribuyenteService service;

    /**
     * Endpoint para obtener un contribuyente por su número de documento.
     *
     * @param documento RUC o DNI a consultar.
     * @return ResponseEntity con el contribuyente encontrado o un error 404.
     */

    @GetMapping("/{documento}")
    public ResponseEntity<Contribuyente> obtenerContribuyente(@PathVariable String documento){

        log.info("Controller - Obtener Documento del Contribuyente: {}", documento);
        return service.obtenerPorDocumento(documento)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
