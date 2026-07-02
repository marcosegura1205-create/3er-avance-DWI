package pe.edu.utp.consultas_medicas.service;

import pe.edu.utp.consultas_medicas.dto.request.CitaRequest;
import pe.edu.utp.consultas_medicas.dto.response.CitaResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Interfaz del servicio de citas médicas.
 *
 * @author Sistema de Consultas Médicas
 * @version 1.0
 * @since 2026
 */
public interface CitaService {

    /**
     * Lista todas las citas.
     *
     * @return Lista de citas.
     */
    List<CitaResponse> listarTodos();

    /**
     * Busca una cita por ID.
     *
     * @param id ID de la cita.
     * @return Datos de la cita.
     */
    CitaResponse buscarPorId(Long id);

    /**
     * Crea una nueva cita.
     *
     * @param request  Datos de la cita.
     * @param username Username del usuario que crea.
     * @return Cita creada.
     */
    CitaResponse crear(CitaRequest request, String username);

    /**
     * Actualiza una cita existente.
     *
     * @param id      ID de la cita.
     * @param request Nuevos datos.
     * @return Cita actualizada.
     */
    CitaResponse actualizar(Long id, CitaRequest request);

    /**
     * Cancela una cita.
     *
     * @param id ID de la cita.
     * @return Cita cancelada.
     */
    CitaResponse cancelar(Long id);

    /**
     * Reprograma una cita.
     *
     * @param id     ID de la cita.
     * @param request Nueva fecha y hora.
     * @return Cita reprogramada.
     */
    CitaResponse reprogramar(Long id, CitaRequest request);

    /**
     * Elimina una cita físicamente.
     *
     * @param id ID de la cita.
     */
    void eliminar(Long id);

    /**
     * Lista las citas del día.
     *
     * @param fecha Fecha de búsqueda.
     * @return Lista de citas.
     */
    List<CitaResponse> listarCitasDeHoy(LocalDate fecha);

    /**
     * Lista las citas de un médico.
     *
     * @param medicoId ID del médico.
     * @param fecha  Fecha de búsqueda.
     * @return Lista de citas.
     */
    List<CitaResponse> listarCitasPorMedico(Long medicoId, LocalDate fecha);

    /**
     * Lista el historial de citas de un paciente.
     *
     * @param pacienteId ID del paciente.
     * @return Lista de citas.
     */
    List<CitaResponse> listarHistorialPaciente(Long pacienteId);
}