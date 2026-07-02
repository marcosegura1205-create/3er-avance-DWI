package pe.edu.utp.consultas_medicas.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.consultas_medicas.dto.request.CitaRequest;
import pe.edu.utp.consultas_medicas.dto.response.CitaResponse;
import pe.edu.utp.consultas_medicas.dto.response.MedicoResponse;
import pe.edu.utp.consultas_medicas.dto.response.PacienteResponse;
import pe.edu.utp.consultas_medicas.exception.ConflictoHorarioException;
import pe.edu.utp.consultas_medicas.exception.ResourceNotFoundException;
import pe.edu.utp.consultas_medicas.model.entity.Cita;
import pe.edu.utp.consultas_medicas.model.entity.Medico;
import pe.edu.utp.consultas_medicas.model.entity.Paciente;
import pe.edu.utp.consultas_medicas.model.entity.Usuario;
import pe.edu.utp.consultas_medicas.repository.CitaRepository;
import pe.edu.utp.consultas_medicas.repository.MedicoRepository;
import pe.edu.utp.consultas_medicas.repository.PacienteRepository;
import pe.edu.utp.consultas_medicas.repository.UsuarioRepository;
import pe.edu.utp.consultas_medicas.service.CitaService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final UsuarioRepository usuarioRepository;

    public CitaServiceImpl(CitaRepository citaRepository,
                        PacienteRepository pacienteRepository,
                        MedicoRepository medicoRepository,
                        UsuarioRepository usuarioRepository) {
        this.citaRepository = citaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public List<CitaResponse> listarTodos() {
        return citaRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CitaResponse buscarPorId(Long id) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con ID: " + id));
        return toResponse(cita);
    }

    @Override
    public CitaResponse crear(CitaRequest request, String username) {
        Paciente paciente = pacienteRepository.findById(request.getPacienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado con ID: " + request.getPacienteId()));

        Medico medico = medicoRepository.findById(request.getMedicoId())
                .orElseThrow(() -> new ResourceNotFoundException("Médico no encontrado con ID: " + request.getMedicoId()));

        Usuario creador = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));

        validarConflicto(medico.getId(), request.getFecha(), request.getHora(), null);

        Cita cita = new Cita();
        cita.setPaciente(paciente);
        cita.setMedico(medico);
        cita.setFecha(request.getFecha());
        cita.setHora(request.getHora());
        cita.setMotivo(request.getMotivo());
        cita.setObservaciones(request.getObservaciones());
        cita.setEstado(Cita.EstadoCita.PROGRAMADA);
        cita.setCreadoPor(creador);

        cita = citaRepository.save(cita);
        return toResponse(cita);
    }

    @Override
    public CitaResponse actualizar(Long id, CitaRequest request) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con ID: " + id));

        validarConflicto(request.getMedicoId(), request.getFecha(), request.getHora(), id);

        Paciente paciente = pacienteRepository.findById(request.getPacienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));

        Medico medico = medicoRepository.findById(request.getMedicoId())
                .orElseThrow(() -> new ResourceNotFoundException("Médico no encontrado"));

        cita.setPaciente(paciente);
        cita.setMedico(medico);
        cita.setFecha(request.getFecha());
        cita.setHora(request.getHora());
        cita.setMotivo(request.getMotivo());
        cita.setObservaciones(request.getObservaciones());
        cita.setActualizadoEn(LocalDateTime.now());

        cita = citaRepository.save(cita);
        return toResponse(cita);
    }

    @Override
    public CitaResponse cancelar(Long id) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con ID: " + id));

        cita.setEstado(Cita.EstadoCita.CANCELADA);
        cita.setActualizadoEn(LocalDateTime.now());

        cita = citaRepository.save(cita);
        return toResponse(cita);
    }

    @Override
    public CitaResponse reprogramar(Long id, CitaRequest request) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con ID: " + id));

        validarConflicto(cita.getMedico().getId(), request.getFecha(), request.getHora(), id);

        cita.setFecha(request.getFecha());
        cita.setHora(request.getHora());
        cita.setEstado(Cita.EstadoCita.REPROGRAMADA);
        cita.setActualizadoEn(LocalDateTime.now());

        cita = citaRepository.save(cita);
        return toResponse(cita);
    }

    @Override
    public void eliminar(Long id) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con ID: " + id));
        citaRepository.delete(cita);
    }

    @Override
    public List<CitaResponse> listarCitasDeHoy(LocalDate fecha) {
        return citaRepository.findCitasDeHoy(fecha).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<CitaResponse> listarCitasPorMedico(Long medicoId, LocalDate fecha) {
        return citaRepository.findByMedicoAndFecha(medicoId, fecha).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<CitaResponse> listarHistorialPaciente(Long pacienteId) {
        return citaRepository.findHistorialPaciente(pacienteId).stream()
                .map(this::toResponse)
                .toList();
    }

    private void validarConflicto(Long medicoId, LocalDate fecha, LocalTime hora, Long excludeId) {
        var conflicto = citaRepository.findCitaConflicto(medicoId, fecha, hora);
        if (conflicto.isPresent()) {
            Cita c = conflicto.get();
            if (excludeId == null || !c.getId().equals(excludeId)) {
                throw new ConflictoHorarioException(
                        "El médico ya tiene una cita programada en esa fecha y hora"
                );
            }
        }
    }

    private CitaResponse toResponse(Cita cita) {
        CitaResponse response = new CitaResponse();
        response.setId(cita.getId());
        response.setFecha(cita.getFecha());
        response.setHora(cita.getHora());
        response.setEstado(cita.getEstado());
        response.setMotivo(cita.getMotivo());
        response.setObservaciones(cita.getObservaciones());
        response.setCreadoEn(cita.getCreadoEn());
        response.setActualizadoEn(cita.getActualizadoEn());

        if (cita.getCreadoPor() != null) {
            response.setCreadoPor(cita.getCreadoPor().getUsername());
        }

        if (cita.getPaciente() != null) {
            PacienteResponse paciente = new PacienteResponse();
            paciente.setId(cita.getPaciente().getId());
            paciente.setDni(cita.getPaciente().getDni());
            paciente.setNombre(cita.getPaciente().getNombre());
            paciente.setApellido(cita.getPaciente().getApellido());
            response.setPaciente(paciente);
        }

        if (cita.getMedico() != null) {
            MedicoResponse medico = new MedicoResponse();
            medico.setId(cita.getMedico().getId());
            medico.setNombre(cita.getMedico().getNombre());
            medico.setApellido(cita.getMedico().getApellido());
            medico.setEspecialidad(cita.getMedico().getEspecialidad());
            response.setMedico(medico);
        }

        return response;
    }
}