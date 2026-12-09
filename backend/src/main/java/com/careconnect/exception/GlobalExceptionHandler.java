package com.careconnect.exception;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    record ErrorDto(int status,String message,Map<String,String> errors) {}
    @ExceptionHandler(ApiException.class) ResponseEntity<ErrorDto> domain(ApiException e) { return result(e.status,e.getMessage(),Map.of()); }
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ErrorDto> validation(MethodArgumentNotValidException e) {
        Map<String,String> errors=new TreeMap<>(); e.getBindingResult().getFieldErrors().forEach(f->errors.put(f.getField(),f.getDefaultMessage()));
        return result(400,"Validation failed",errors);
    }
    @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<ErrorDto> constraint(Exception e) { return result(409,"Duplicate contact, occupied appointment slot, or invalid relationship",Map.of()); }
    @ExceptionHandler({IllegalArgumentException.class,MethodArgumentTypeMismatchException.class,HttpMessageNotReadableException.class}) ResponseEntity<ErrorDto> bad(Exception e) { return result(400,"Invalid request value or date format",Map.of()); }
    @ExceptionHandler(AccessDeniedException.class) ResponseEntity<ErrorDto> forbidden(Exception e) { return result(403,"Permission denied",Map.of()); }
    @ExceptionHandler(Exception.class) ResponseEntity<ErrorDto> unexpected(Exception e) { return result(500,"Unexpected server error",Map.of()); }
    private ResponseEntity<ErrorDto> result(int status,String message,Map<String,String> errors) { return ResponseEntity.status(status).body(new ErrorDto(status,message,errors)); }
}
