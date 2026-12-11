package com.example.approval.exception;
import com.example.approval.dto.common.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
@RestControllerAdvice
public class GlobalExceptionHandler {
 @ExceptionHandler(ResourceNotFoundException.class) public ResponseEntity<ApiErrorResponse> notFound(Exception e,HttpServletRequest r){return build(HttpStatus.NOT_FOUND,e.getMessage(),r,Map.of());}
 @ExceptionHandler(NoResourceFoundException.class) public ResponseEntity<ApiErrorResponse> noRoute(Exception e,HttpServletRequest r){return build(HttpStatus.NOT_FOUND,"Endpoint not found",r,Map.of());}
 @ExceptionHandler(ForbiddenException.class) public ResponseEntity<ApiErrorResponse> forbidden(Exception e,HttpServletRequest r){return build(HttpStatus.FORBIDDEN,e.getMessage(),r,Map.of());}
 @ExceptionHandler(MissingRequestHeaderException.class) public ResponseEntity<ApiErrorResponse> missing(MissingRequestHeaderException e,HttpServletRequest r){return build(HttpStatus.BAD_REQUEST,"Missing request header '"+e.getHeaderName()+"'",r,Map.of());}
 @ExceptionHandler(BadRequestException.class) public ResponseEntity<ApiErrorResponse> bad(Exception e,HttpServletRequest r){return build(HttpStatus.BAD_REQUEST,e.getMessage(),r,Map.of());}
 @ExceptionHandler(HttpMessageNotReadableException.class) public ResponseEntity<ApiErrorResponse> unreadable(Exception e,HttpServletRequest r){return build(HttpStatus.BAD_REQUEST,"Malformed JSON or invalid enum value",r,Map.of());}
 @ExceptionHandler(MethodArgumentTypeMismatchException.class) public ResponseEntity<ApiErrorResponse> mismatch(MethodArgumentTypeMismatchException e,HttpServletRequest r){return build(HttpStatus.BAD_REQUEST,"Invalid value for parameter '"+e.getName()+"'",r,Map.of());}
 @ExceptionHandler({IllegalArgumentException.class}) public ResponseEntity<ApiErrorResponse> illegal(Exception e,HttpServletRequest r){return build(HttpStatus.BAD_REQUEST,e.getMessage(),r,Map.of());}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ApiErrorResponse> validation(MethodArgumentNotValidException e,HttpServletRequest r){
  Map<String,String> errors=new LinkedHashMap<>(); e.getBindingResult().getFieldErrors().forEach(x->errors.put(x.getField(),x.getDefaultMessage()));
  return build(HttpStatus.BAD_REQUEST,"Validation failed",r,errors);
 }
 @ExceptionHandler(DuplicateKeyException.class) public ResponseEntity<ApiErrorResponse> duplicate(Exception e,HttpServletRequest r){return build(HttpStatus.CONFLICT,"Duplicate value violates a unique index",r,Map.of());}
 @ExceptionHandler(HttpRequestMethodNotSupportedException.class) public ResponseEntity<ApiErrorResponse> method(Exception e,HttpServletRequest r){return build(HttpStatus.METHOD_NOT_ALLOWED,e.getMessage(),r,Map.of());}
 @ExceptionHandler(Exception.class) public ResponseEntity<ApiErrorResponse> other(Exception e,HttpServletRequest r){return build(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected server error",r,Map.of());}
 private ResponseEntity<ApiErrorResponse> build(HttpStatus s,String m,HttpServletRequest r,Map<String,String> errors){
  return ResponseEntity.status(s).body(new ApiErrorResponse(false,m,s.value(),r.getRequestURI(),Instant.now(),errors));
 }
}
