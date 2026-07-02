package pe.edu.utp.consultas_medicas.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA que representa a un médico del sistema.
 
 * Un médico tiene horarios de atención definidos por día de semana.
 * Puede atender múltiples pacientes a través de las citas.
 
 *
 * @author Sistema de Consultas Médicas
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "medicos")
@Getter
@Setter
public class Medico {

    /**
     * Identificador único del médico.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre del médico.
     */
    @Column(name = "nombre", nullable = false)
    private String nombre;

    /**
     * Apellido del médico.
     */
    @Column(name = "apellido", nullable = false)
    private String apellido;

    /**
     * Especialidad del médico (Cardiología, Pediatría, etc.).
     */
    @Column(name = "especialidad", nullable = false)
    private String especialidad;

    /**
     * Número de colegiatura del médico (único).
     */
    @Column(name = "colegiatura", unique = true)
    private String colegiatura;

    /**
     * Teléfono de contacto del médico.
     */
    @Column(name = "telefono")
    private String telefono;

    /**
     * Email del médico.
     */
    @Column(name = "email")
    private String email;

    /**
     * Indica si el médico está activo y disponible para atender citas.
     */
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    /**
     * Lista de horarios de atención del médico.
     
     * Relación uno a muchos con {@link HorarioMedico}.
     * Un médico puede tener múltiples horarios (mañana/tarde) por cada día.
     
     */
    @OneToMany(mappedBy = "medico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HorarioMedico> horarios = new ArrayList<>();

    /**
     * Fecha de creación del registro.
     */
    @Column(name = "creadoEn", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    /**
     * Construye la entidad.
     */
    public Medico() {
        // Constructor requerido por JPA.
    }

    /**
     * Agrega un horario al médico.
     *
     * @param horario Horario a agregar.
     */
    public void addHorario(HorarioMedico horario) {
        horarios.add(horario);
        horario.setMedico(this);
    }

    /**
     * Remueve un horario del médico.
     *
     * @param horario Horario a remover.
     */
    public void removeHorario(HorarioMedico horario) {
        horarios.remove(horario);
        horario.setMedico(null);
    }
}