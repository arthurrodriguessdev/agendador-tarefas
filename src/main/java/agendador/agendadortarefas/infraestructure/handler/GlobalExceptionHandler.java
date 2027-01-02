package agendador.agendadortarefas.infraestructure.handler;

import agendador.agendadortarefas.exception.TarefaNotFound;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(TarefaNotFound.class)
    public ResponseEntity<GlobalErrorMessage> tarefaNotFoundHandler(TarefaNotFound ex){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new GlobalErrorMessage(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GlobalErrorMessage> methodArgumentNotValidHandler(MethodArgumentNotValidException ex){
        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .getFirst()
                .getDefaultMessage();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new GlobalErrorMessage(HttpStatus.BAD_REQUEST, errorMessage)
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<GlobalErrorMessage> constraintViolationHandler(ConstraintViolationException ex){
        String messagesError = ex.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .findFirst()
                .orElse("Os dados informados são inválidos.");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new GlobalErrorMessage(HttpStatus.BAD_REQUEST, messagesError)
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<GlobalErrorMessage> illegalStateHandler(IllegalStateException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new GlobalErrorMessage(HttpStatus.BAD_REQUEST, ex.getMessage())
        );
    }
}