package pe.edu.utp.consultas_medicas.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.consultas_medicas.dto.request.PacienteRequest;
import pe.edu.utp.consultas_medicas.dto.response.PacienteResponse;
import pe.edu.utp.consultas_medicas.exception.ResourceNotFoundException;
import pe.edu.utp.consultas_medicas.exception.ValidationException;
import pe.edu.utp.consultas_medicas.model.entity.Paciente;
import pe.edu.utp.consultas_medicas.repository.PacienteRepository;
import pe.edu.utp.consultas_medicas.service.PacienteService;

import java.util.List;

@Service
@Transactional
public class PacienteServiceImpl implements PacienteService {

    private final PacienteRepository pacienteRepository;

    public PacienteServiceImpl(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    @Override
    public List<PacienteResponse> listarTodos() {
        return pacienteRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public PacienteResponse buscarPorId(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado con ID: " + id));
        return toResponse(paciente);
    }

    @Override
    public PacienteResponse crear(PacienteRequest request) {
        if (pacienteRepository.findByDni(request.getDni()).isPresent()) {
            throw new ValidationException("Ya existe un paciente con el DNI: " + request.getDni());
        }

        Paciente paciente = new Paciente();
        paciente.setDni(request.getDni());
        paciente.setNombre(request.getNombre());
        paciente.setApellido(request.getApellido());
        paciente.setFechaNacimiento(request.getFechaNacimiento());
        paciente.setTelefono(request.getTelefono());
        paciente.setEmail(request.getEmail());
        paciente.setDireccion(request.getDireccion());
        paciente.setGenero(request.getGenero());

        paciente = pacienteRepository.save(paciente);
        return toResponse(paciente);
    }

    @Override
    public PacienteResponse actualizar(Long id, PacienteRequest request) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado con ID: " + id));

        if (!paciente.getDni().equals(request.getDni())
                && pacienteRepository.findByDni(request.getDni()).isPresent()) {
            throw new ValidationException("Ya existe un paciente con el DNI: " + request.getDni());
        }

        paciente.setDni(request.getDni());
        paciente.setNombre(request.getNombre());
        paciente.setApellido(request.getApellido());
        paciente.setFechaNacimiento(request.getFechaNacimiento());
        paciente.setTelefono(request.getTelefono());
        paciente.setEmail(request.getEmail());
        paciente.setDireccion(request.getDireccion());
        paciente.setGenero(request.getGenero());

        paciente = pacienteRepository.save(paciente);
        return toResponse(paciente);
    }

    @Override
    public void eliminar(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado con ID: " + id));
        pacienteRepository.delete(paciente);
    }

    @Override
    public List<PacienteResponse> buscar(String q) {
        return pacienteRepository.searchByTerm(q).stream()
                .map(this::toResponse)
                .toList();
    }

    private PacienteResponse toResponse(Paciente paciente) {
        PacienteResponse response = new PacienteResponse();
        response.setId(paciente.getId());
        response.setDni(paciente.getDni());
        response.setNombre(paciente.getNombre());
        response.setApellido(paciente.getApellido());
        response.setFechaNacimiento(paciente.getFechaNacimiento());
        response.setTelefono(paciente.getTelefono());
        response.setEmail(paciente.getEmail());
        response.setDireccion(paciente.getDireccion());
        response.setGenero(paciente.getGenero());
        response.setCreadoEn(paciente.getCreadoEn());
        return response;
    }
}