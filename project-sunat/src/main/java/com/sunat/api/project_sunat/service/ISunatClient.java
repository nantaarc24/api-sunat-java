package com.sunat.api.project_sunat.service;

import com.sunat.api.project_sunat.dto.SunatResponseDTO;

import java.util.Optional;

public interface ISunatClient {

    Optional<SunatResponseDTO> consultarSunat(String numeroDocumento);
}
