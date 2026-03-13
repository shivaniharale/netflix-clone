package com.netflix.clone.exceptions;

import org.apache.catalina.connector.ClientAbortException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

import java.time.Instant;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log= LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BadCredentialException.class)
    public ResponseEntity<Map<String,Object>> handleBadCredentials(BadCredentialException exception){
        log.warn("Bad Credential Exception: {}",exception);
        return buildResponse(HttpStatus.UNAUTHORIZED,exception.getMessage());

    }

    @ExceptionHandler(AccountDeactivatedException.class)
    public ResponseEntity<Map<String,Object>> handleAccountDeactivated(AccountDeactivatedException exception){
        log.warn("Account Deactivated Exception: {}",exception);
        return buildResponse(HttpStatus.FORBIDDEN,exception.getMessage());

    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Map<String,Object>> handleEmailAlreadyExists(EmailAlreadyExistsException exception){
        log.warn("Email Already Exists Exception: {}",exception);
        return buildResponse(HttpStatus.CONFLICT,exception.getMessage());

    }

    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<Map<String,Object>> handleEmailNotVerified(EmailNotVerifiedException exception){
        log.warn("Email Not VerifiedE xceptionn: {}",exception);
        return buildResponse(HttpStatus.FORBIDDEN,exception.getMessage());

    }

    @ExceptionHandler(EmailSendingException.class)
    public ResponseEntity<Map<String,Object>> handleEmailSending(EmailSendingException exception){
        log.warn("Email Sending Exception: {}",exception);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,exception.getMessage());

    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String,Object>> handleInvalidCredentials(InvalidCredentialsException exception){
        log.warn("Invalid Credentials Exception: {}",exception);
        return buildResponse(HttpStatus.BAD_REQUEST,exception.getMessage());

    }

    @ExceptionHandler(InvalidRoleException.class)
    public ResponseEntity<Map<String,Object>> handleInvalidRole(InvalidRoleException exception){
        log.warn("Invalid Role Exception: {}",exception);
        return buildResponse(HttpStatus.BAD_REQUEST,exception.getMessage());

    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<Map<String,Object>> handleInvalidToken(InvalidTokenException exception){
        log.warn("Invalid Token Exception: {}",exception);
        return buildResponse(HttpStatus.BAD_REQUEST,exception.getMessage());

    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String,Object>> handleResourceNotFound(ResourceNotFoundException exception){
        log.warn("Resource Not Found Exception: {}",exception);
        return buildResponse(HttpStatus.NOT_FOUND,exception.getMessage());

    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handleMethodArgumentNotValid(MethodArgumentNotValidException exception){
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .orElse("Invalid Request");

        HttpStatus status = HttpStatus.BAD_REQUEST;

        return ResponseEntity.status(status).body( Map.of("timestamp", Instant.now(),"status",status.value(),"error",message));

    }

    @ExceptionHandler({AsyncRequestNotUsableException.class, ClientAbortException.class})
    public void handleClientException(Exception e){
        log.debug("Client closed connection during streaming (expected for video seeking/buffering): {}",e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> handleGeneric(Exception e){
        log.warn("Exception: {}",e.getMessage(),e);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,e.getMessage());
    }

    private  ResponseEntity<Map<String,Object>> buildResponse(HttpStatus httpStatus,String message ){
        Map<String,Object> body = Map.of("timestamp", Instant.now(),"error",message);
        return ResponseEntity.status(httpStatus).body(body);
    }




}
