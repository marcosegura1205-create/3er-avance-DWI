package pe.edu.utp.consultas_medicas.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class ConflictoHorarioException extends RuntimeException {

    public ConflictoHorarioException(String message) {
        super(message);
    }

    public ConflictoHorarioException(String message, Throwable cause) {
        super(message, cause);
    }
}