package com.ns.examentecnico.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

// Arquitectura: Intercepta las excepciones lanzadas por cualquier controlador en la aplicación
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. CAPTURA DE LA REGLA DE ORO (Validación Congruente Front -> Back)
    // Se dispara cuando falla un @NotNull, @Pattern, @Min en un DTO.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // Mapea los errores de los campos en una lista limpia de strings
        List<String> errores = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());

        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Error de Validación",
                "Uno o más campos no cumplen con las reglas de negocio.",
                errores
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST); // HTTP 400
    }

    // 2. CAPTURA DE ERRORES DE LÓGICA DE NEGOCIO (Ej. ID no existe, Soft Delete inválido)
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorResponseDTO> handleReglaNegocioException(ReglaNegocioException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Regla de Negocio Rota",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST); // HTTP 400
    }

    // 3. CAPTURA DE ERRORES DE AUTENTICACIÓN (Login incorrecto)
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponseDTO> handleBadCredentialsException(BadCredentialsException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.UNAUTHORIZED.value(),
                "No Autorizado",
                "Usuario o contraseña incorrectos." // Mensaje ambiguo por seguridad
        );
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED); // HTTP 401
    }

    // 4. CAPTURA DE PERMISOS INSUFICIENTES (RBAC - Falla de @PreAuthorize)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> handleAccessDeniedException(AccessDeniedException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.FORBIDDEN.value(),
                "Acceso Denegado",
                "No tiene los permisos necesarios para realizar esta acción."
        );
        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN); // HTTP 403
    }

    // 5. RED DE SEGURIDAD (Cualquier error no contemplado, ej. caída de base de datos)
    // Regla DURA: Cero exposición de Stacktraces al cliente.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGlobalException(Exception ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Error Interno",
                "Ocurrió un error inesperado en el servidor. Contacte al administrador."
        );
        // Nota: En un entorno real, aquí se usaría un Logger (ej. SLF4J) para guardar el ex.getMessage() internamente.
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR); // HTTP 500
    }
}