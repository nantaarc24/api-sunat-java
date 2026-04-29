package com.sunat.api.project_sunat.service;

import com.sunat.api.project_sunat.dto.SunatResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;
/**
 * Cliente para el consumo de la API externa de Sunat.
 * Implementa ISunatClient siguiendo el principio de Inversión de Dependencias.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SunatClientImpl implements ISunatClient{

    private final RestTemplate restTemplate;

    @Value("${api.sunat.url}")
    private String apiUrl;

    @Value("${api.sunat.token}")
    private String token;

    @Override
    public Optional<SunatResponseDTO> consultarSunat(String numeroDocumento) {

        try {
            String url = String.format("%s%s?token=%s", apiUrl, numeroDocumento, token);

            log.info("Consultando API externa para el documento: {}", numeroDocumento);

            SunatResponseDTO response = restTemplate.getForObject(url, SunatResponseDTO.class);
            return Optional.ofNullable(response);
        }
        catch (Exception e){
            log.error("Error al consultar API externa: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
