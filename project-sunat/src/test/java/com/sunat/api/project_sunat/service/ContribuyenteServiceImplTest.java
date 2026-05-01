package com.sunat.api.project_sunat.service;

import com.sunat.api.project_sunat.dto.SunatResponseDTO;
import com.sunat.api.project_sunat.model.Contribuyente;
import com.sunat.api.project_sunat.repository.ContribuyenteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para {@link ContribuyenteServiceImpl}.
 *
 * <p>Verifica la lógica de negocio del servicio bajo distintos escenarios
 * de disponibilidad de datos, aplicando el patrón Arrange-Act-Assert (AAA).</p>
 *
 * <p>No levanta contexto de Spring ({@code @ExtendWith(MockitoExtension.class)}),
 * por lo que todas las dependencias son sustituidas por mocks de Mockito,
 * garantizando pruebas rápidas y completamente aisladas.</p>
 *
 * @author Fernando Tapia
 * @version 1.0
 * @see ContribuyenteServiceImpl
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias - ContribuyenteServiceImpl")
class ContribuyenteServiceImplTest {

    /**
     * Mock del repositorio JPA.
     * Simula el acceso a la base de datos PostgreSQL sin realizar
     * ninguna consulta real.
     */
    @Mock
    private ContribuyenteRepository repository;

    /**
     * Mock del cliente externo de SUNAT.
     * Simula las llamadas HTTP a la API de terceros (apisperu.com)
     * sin realizar peticiones de red reales.
     */
    @Mock
    private ISunatClient sunatClient;

    /**
     * Instancia real del servicio bajo prueba.
     * Mockito inyecta automáticamente los mocks declarados arriba
     * mediante {@code @InjectMocks}.
     */
    @InjectMocks
    private ContribuyenteServiceImpl service;

    /**
     * Contribuyente preconstruido que representa un registro
     * ya existente en la base de datos local.
     * Reutilizado en los escenarios que requieren datos locales.
     */
    private Contribuyente contribuyenteExistente;

    /**
     * DTO preconstruido que simula la respuesta de la API externa de SUNAT.
     * Reutilizado en los escenarios que prueban la consulta al cliente externo.
     */
    private SunatResponseDTO sunatResponseDTO;

    /**
     * Inicializa los datos de prueba compartidos antes de cada test.
     *
     * <p>Se construyen dos objetos reutilizables:</p>
     * <ul>
     *   <li>{@code contribuyenteExistente}: simula un registro encontrado en la BD local.</li>
     *   <li>{@code sunatResponseDTO}: simula la respuesta de la API externa de SUNAT.</li>
     * </ul>
     */
    @BeforeEach
    void setUp(){
        contribuyenteExistente = new Contribuyente();
        contribuyenteExistente.setNumeroDocumento("20100070970");
        contribuyenteExistente.setNombreRazonSocial("EMPRESA TEST SAC");
        contribuyenteExistente.setEstado("ACTIVO");
        contribuyenteExistente.setCondicion("HABIDO");
        contribuyenteExistente.setDireccion("AV. TEST 123");
        contribuyenteExistente.setUbigeo("150101");

        sunatResponseDTO = new SunatResponseDTO();
        sunatResponseDTO.setRuc("20600897817");
        sunatResponseDTO.setRazonSocial("NUEVA EMPRESA SAC");
        sunatResponseDTO.setEstado("ACTIVO");
        sunatResponseDTO.setCondicion("HABIDO");
        sunatResponseDTO.setDireccion("JR. NUEVO 456");
        sunatResponseDTO.setUbigeo("150102");
    }

    /**
     * Escenario 1: El contribuyente ya existe en la base de datos local.
     *
     * <p>Verifica que cuando el repositorio encuentra el registro por número de documento,
     * el servicio lo retorna directamente sin contactar la API externa ni persistir
     * ningún dato nuevo. Aplica la estrategia Cache-Aside: la BD local actúa como caché.</p>
     *
     * <p><b>Comportamiento esperado:</b></p>
     * <ul>
     *   <li>Retorna un {@code Optional} con el contribuyente encontrado.</li>
     *   <li>{@code sunatClient.consultarSunat()} nunca es invocado.</li>
     *   <li>{@code repository.save()} nunca es invocado.</li>
     * </ul>
     */
    @Test
    @DisplayName("Debe retornar contribuyente desde la BD local cuando ya existe")
    void obtenerPorDocumento_cuandoExisteEnLocal_retornaDeDB() {
        //Arrange
        String ruc = "20100070970";
        when(repository.findByNumeroDocumento(ruc))
                .thenReturn(Optional.of(contribuyenteExistente));

        //Act
        Optional<Contribuyente> resultado = service.obtenerPorDocumento(ruc);

        //Assert
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getNumeroDocumento()).isEqualTo(ruc);
        assertThat(resultado.get().getNombreRazonSocial()).isEqualTo("EMPRESA TEST SAC");

        verify(sunatClient, never()).consultarSunat(any());

    }

    /**
     * Escenario 2: El contribuyente no existe en local y la API externa responde exitosamente.
     *
     * <p>Verifica el flujo completo de recuperación externa: cuando el repositorio local
     * no encuentra el RUC, el servicio delega a {@link ISunatClient}, mapea el DTO
     * recibido a la entidad {@link Contribuyente} y lo persiste en la base de datos.</p>
     *
     * <p><b>Comportamiento esperado:</b></p>
     * <ul>
     *   <li>Retorna un {@code Optional} con el contribuyente recién guardado.</li>
     *   <li>{@code sunatClient.consultarSunat()} es invocado exactamente una vez.</li>
     *   <li>{@code repository.save()} es invocado exactamente una vez.</li>
     * </ul>
     */
    @Test
    @DisplayName("Debe consultar API externa y guardar cuando no existe en local")
    void obtenerPorDocumento_cuandoNoExisteEnLocal_consultaExternoYGuarda() {
        // Arrange
        String ruc = "20600897817";
        Contribuyente contribuyenteGuardado = new Contribuyente();
        contribuyenteGuardado.setNumeroDocumento(ruc);
        contribuyenteGuardado.setNombreRazonSocial("NUEVA EMPRESA SAC");

        when(repository.findByNumeroDocumento(ruc)).thenReturn(Optional.empty());
        when(sunatClient.consultarSunat(ruc)).thenReturn(Optional.of(sunatResponseDTO));
        when(repository.save(any(Contribuyente.class))).thenReturn(contribuyenteGuardado);

        // Act
        Optional<Contribuyente> resultado = service.obtenerPorDocumento(ruc);

        // Assert
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getNumeroDocumento()).isEqualTo(ruc);
        assertThat(resultado.get().getNombreRazonSocial()).isEqualTo("NUEVA EMPRESA SAC");

        verify(sunatClient, times(1)).consultarSunat(eq(ruc));
        verify(repository, times(1)).save(any(Contribuyente.class));

    }

    /**
     * Escenario 3: El RUC no existe ni en la BD local ni en la API externa.
     *
     * <p>Verifica que el servicio maneja correctamente la ausencia total de datos.
     * Cuando tanto el repositorio como el cliente externo retornan {@code Optional.empty()},
     * el servicio debe propagarlo sin lanzar excepciones ni intentar persistir nada.</p>
     *
     * <p><b>Comportamiento esperado:</b></p>
     * <ul>
     *   <li>Retorna {@code Optional.empty()}.</li>
     *   <li>{@code repository.save()} nunca es invocado.</li>
     * </ul>
     */
    @Test
    @DisplayName("Debe retornar Optional vacío cuando no existe en local ni en API externa")
    void obtenerPorDocumento_cuandoNoExisteEnNingunLado_retornaVacio() {
        String ruc = "99999999999";
        when(repository.findByNumeroDocumento(ruc)).thenReturn(Optional.empty());
        when(sunatClient.consultarSunat(ruc)).thenReturn(Optional.empty());

        Optional<Contribuyente> resultado = service.obtenerPorDocumento(ruc);

        assertThat(resultado).isEmpty();
        verify(repository, never()).save(any());

    }

    /**
     * Escenario 4: Verifica la integridad del mapeo entre el DTO y la entidad persistida.
     *
     * <p>Utiliza {@code thenAnswer(inv -> inv.getArgument(0))} para capturar el objeto
     * real que el servicio pasa a {@code repository.save()}, permitiendo inspeccionar
     * cada campo mapeado internamente por el método privado {@code mapearDtoAEntidad()}.</p>
     *
     * <p><b>Comportamiento esperado:</b></p>
     * <ul>
     *   <li>Cada campo de {@link SunatResponseDTO} es transferido al campo correspondiente
     *       de {@link Contribuyente} sin pérdida ni transformación de datos.</li>
     * </ul>
     */
    @Test
    @DisplayName("Debe mapear correctamente todos los campos del DTO a la entidad")
    void obtenerPorDocumento_cuandoGuardaExterno_mapeaCamposCorrectamente() {
        // Arrange
        String ruc = "20600897817";
        when(repository.findByNumeroDocumento(ruc)).thenReturn(Optional.empty());
        when(sunatClient.consultarSunat(ruc)).thenReturn(Optional.of(sunatResponseDTO));
        when(repository.save(any(Contribuyente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Optional<Contribuyente> resultado = service.obtenerPorDocumento(ruc);

        // Assert — validamos que cada campo fue mapeado correctamente
        assertThat(resultado).isPresent();
        Contribuyente entidad = resultado.get();

        assertThat(entidad.getNumeroDocumento()).isEqualTo(sunatResponseDTO.getRuc());
        assertThat(entidad.getNombreRazonSocial()).isEqualTo(sunatResponseDTO.getRazonSocial());
        assertThat(entidad.getEstado()).isEqualTo(sunatResponseDTO.getEstado());
        assertThat(entidad.getCondicion()).isEqualTo(sunatResponseDTO.getCondicion());
        assertThat(entidad.getDireccion()).isEqualTo(sunatResponseDTO.getDireccion());
        assertThat(entidad.getUbigeo()).isEqualTo(sunatResponseDTO.getUbigeo());

    }

    /**
     * Escenario 5: La BD local siempre tiene precedencia sobre la API externa.
     *
     * <p>Verifica el principio de prioridad del patrón Cache-Aside: si el dato
     * se encuentra en la base de datos local, bajo ninguna circunstancia debe
     * producirse una llamada a la API externa, incluso si ésta pudiera responder.</p>
     *
     * <p>Utiliza {@code verifyNoInteractions(sunatClient)} para garantizar que
     * el mock del cliente externo no fue tocado en absoluto durante la ejecución.</p>
     *
     * <p><b>Comportamiento esperado:</b></p>
     * <ul>
     *   <li>El mock {@code sunatClient} no recibe ninguna invocación.</li>
     * </ul>
     */
    @Test
    @DisplayName("Debe priorizar la BD local sobre la API externa cuando ambas tienen el dato")
    void obtenerPorDocumento_cuandoExisteEnLocal_nuncaLlamaAPIExterna() {
        String ruc = "20100070970";
        when(repository.findByNumeroDocumento(ruc))
                .thenReturn(Optional.of(contribuyenteExistente));

        service.obtenerPorDocumento(ruc);

        verifyNoInteractions(sunatClient);
    }
}