package com.sunat.api.project_sunat.service;

import com.sunat.api.project_sunat.dto.SunatResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para {@link SunatClientImpl}.
 *
 * <p>Verifica el comportamiento del cliente HTTP ante distintos escenarios:
 * respuestas exitosas, respuestas nulas y excepciones de red o del servidor.</p>
 *
 * <p>Los campos anotados con {@code @Value} no se inyectan automáticamente
 * porque no se levanta contexto de Spring. Se utiliza {@link ReflectionTestUtils}
 * para asignarlos manualmente en {@code @BeforeEach}.</p>
 *
 * @author Fernando Tapia
 * @version 1.0
 * @see SunatClientImpl
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias - SunatClientImpl")
class SunatClientImplTest {

    /**
     * Mock de {@link RestTemplate}.
     * Intercepta las llamadas HTTP reales para devolverresultados controlados
     * sin realizar ninguna petición de red.
     */
    @Mock
    private RestTemplate restTemplate;

    /**
     * Instancia real del cliente bajo prueba.
     * Mockito inyecta el {@code restTemplate} mockeado mediante {@code @InjectMocks}.
     */
    @InjectMocks
    private SunatClientImpl sunatClient;

    /**
     * URL base de la API externa de SUNAT utilizada como valor de {@code api.sunat.url}.
     * Se inyecta manualmente con {@link ReflectionTestUtils} en el {@code setUp()}.
     */
    private static final String API_URL = "https://dniruc.apisperu.com/api/v1/ruc/";

    /**
     * Token JWT de autenticación utilizado como valor de {@code api.sunat.token}.
     * Se usa un valor de prueba genérico para no exponer credenciales reales.
     */
    private static final String TOKEN = "test-token-123";

    /**
     * RUC de prueba utilizado como número de documento en todos los escenarios.
     * Corresponde a un número de RUC válido de 11 dígitos.
     */
    private static final String RUC = "20100070970";

    /**
     * Inyecta manualmente los campos {@code @Value} antes de cada test.
     *
     * <p>Como la clase de test no levanta contexto de Spring,
     * {@code @Value("${api.sunat.url}")} y {@code @Value("${api.sunat.token}")}
     * no se procesan automáticamente. {@link ReflectionTestUtils#setField} permite
     * asignarlos por reflexión sin modificar el código de producción.</p>
     */
    @BeforeEach
    void setUp(){
        ReflectionTestUtils.setField(sunatClient, "apiUrl", API_URL);
        ReflectionTestUtils.setField(sunatClient, "token", TOKEN);
    }


    /**
     * Construye un {@link SunatResponseDTO} con datos válidos y completos.
     *
     * <p>Método auxiliar reutilizado por los escenarios que necesitan una respuesta
     * exitosa de la API. Centraliza la construcción del DTO para evitar duplicación
     * y facilitar el mantenimiento de los tests.</p>
     *
     * @return un {@code SunatResponseDTO} con todos los campos inicializados.
     */
    private SunatResponseDTO crearDtoValido(){
        SunatResponseDTO dto = new SunatResponseDTO();
        dto.setRuc(RUC);
        dto.setRazonSocial("EMPRESA DEMO SAC");
        dto.setEstado("ACTIVO");
        dto.setCondicion("HABIDO");
        dto.setDireccion("AV. PRUEBA 999");
        dto.setUbigeo("150101");
        return dto;
    }


    /**
     * Escenario 1: La API externa responde con datos válidos.
     *
     * <p>Verifica que cuando {@link RestTemplate#getForObject} retorna un objeto
     * deserializado correctamente, el cliente lo envuelve en un {@code Optional}
     * y lo retorna sin modificaciones.</p>
     *
     * <p><b>Comportamiento esperado:</b></p>
     * <ul>
     *   <li>Retorna un {@code Optional<SunatResponseDTO>} presente.</li>
     *   <li>El RUC y la razón social del DTO coinciden con los valores configurados.</li>
     * </ul>
     */
    @Test
    @DisplayName("Debe retornar Optional con DTO cuando la API responde exitosamente")
    void consultarSunat_cuandoAPIRespondeOk_retornaDTO(){

        SunatResponseDTO dtoEsperado = crearDtoValido();
        String urlEsperada = API_URL + RUC + "?token=" + TOKEN;

        when(restTemplate.getForObject(eq(urlEsperada), eq(SunatResponseDTO.class)))
                .thenReturn(dtoEsperado);

        Optional<SunatResponseDTO> resultado = sunatClient.consultarSunat(RUC);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getRuc()).isEqualTo(RUC);
        assertThat(resultado.get().getRazonSocial()).isEqualTo("EMPRESA DEMO SAC");
    }

    /**
     * Escenario 2: La API externa retorna {@code null} (RUC no encontrado).
     *
     * <p>Verifica que el cliente maneja correctamente una respuesta nula de
     * {@link RestTemplate#getForObject}, situación que ocurre cuando la API
     * no encuentra el RUC consultado. El valor nulo debe convertirse en
     * {@code Optional.empty()} mediante {@code Optional.ofNullable()}.</p>
     *
     * <p><b>Comportamiento esperado:</b></p>
     * <ul>
     *   <li>Retorna {@code Optional.empty()} sin lanzar {@code NullPointerException}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Debe retornar Optional vacío cuando la API retorna null")
    void consultarSunat_cuandoAPIRetornaNull_retornaVacio() {
        String urlEsperada = API_URL + RUC + "?token=" + TOKEN;

        when(restTemplate.getForObject(eq(urlEsperada), eq(SunatResponseDTO.class)))
                .thenReturn(null);

        Optional<SunatResponseDTO> resultado = sunatClient.consultarSunat(RUC);

        assertThat(resultado).isEmpty();
    }

    /**
     * Escenario 3: La API externa lanza una excepción de red ({@link RestClientException}).
     *
     * <p>Verifica que el bloque {@code try-catch} del cliente captura correctamente
     * los errores de comunicación HTTP (timeouts, conexión rechazada, errores 4xx/5xx)
     * sin propagar la excepción al servicio llamador.</p>
     *
     * <p><b>Comportamiento esperado:</b></p>
     * <ul>
     *   <li>Retorna {@code Optional.empty()} en lugar de propagar la excepción.</li>
     *   <li>El error queda registrado en el log mediante {@code log.error()}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Debe retornar Optional vacío cuando la API lanza excepción")
    void consultarSunat_cuandoAPILanzaExcepcion_retornaVacio() {

        when(restTemplate.getForObject(anyString(), eq(SunatResponseDTO.class)))
                .thenThrow(new RestClientException("Timeout de conexión"));

        Optional<SunatResponseDTO> resultado = sunatClient.consultarSunat(RUC);

        // Assert — nunca debe propagar la excepción, solo retornar vacío
        assertThat(resultado).isEmpty();
    }

    /**
     * Escenario 4: Verifica que la URL se construye con el formato exacto requerido.
     *
     * <p>La URL debe seguir el patrón: {@code {apiUrl}{ruc}?token={token}}.
     * Este test usa {@code verify()} con la URL exacta como argumento para confirmar
     * que el cliente no altera ni omite ninguna parte de la cadena.</p>
     *
     * <p><b>Comportamiento esperado:</b></p>
     * <ul>
     *   <li>{@code restTemplate.getForObject()} es invocado exactamente una vez.</li>
     *   <li>La URL pasada coincide carácter a carácter con el formato esperado.</li>
     * </ul>
     */
    @Test
    @DisplayName("Debe construir la URL con el formato correcto: baseUrl + ruc + token")
    void consultarSunat_debeUsarURLCorrecta() {
        String urlEsperada = API_URL + RUC + "?token=" + TOKEN;

        when(restTemplate.getForObject(eq(urlEsperada), eq(SunatResponseDTO.class)))
                .thenReturn(crearDtoValido());

        sunatClient.consultarSunat(RUC);

        verify(restTemplate, times(1))
                .getForObject(eq(urlEsperada), eq(SunatResponseDTO.class));
    }

    /**
     * Escenario 5: La API lanza una {@link RuntimeException} genérica e inesperada.
     *
     * <p>Verifica que el bloque {@code catch (Exception e)} del cliente es suficientemente
     * amplio para contener cualquier tipo de excepción no chequeada, incluyendo errores
     * inesperados del servidor o fallos en la deserialización del JSON de respuesta.</p>
     *
     * <p><b>Comportamiento esperado:</b></p>
     * <ul>
     *   <li>Retorna {@code Optional.empty()} sin propagar la excepción.</li>
     * </ul>
     */
    @Test
    @DisplayName("Debe manejar cualquier excepción inesperada y retornar Optional vacío")
    void consultarSunat_cuandoExcepcionGenerica_retornaVacio() {
        when(restTemplate.getForObject(anyString(), eq(SunatResponseDTO.class)))
                .thenThrow(new RuntimeException("Error inesperado del servidor"));

        Optional<SunatResponseDTO> resultado = sunatClient.consultarSunat(RUC);

        assertThat(resultado).isEmpty();

    }
}