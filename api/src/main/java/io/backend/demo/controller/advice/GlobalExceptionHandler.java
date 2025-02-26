package io.backend.demo.controller.advice;


import io.backend.demo.model.error.*;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Collections;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiErrorResponse> handleUnauthorisedException(UnauthorizedException ex) {
        ex.printStackTrace();

        ErrorResponse errorResponse = new ErrorResponse(
                ex.getCustomMessage(),
                HttpStatus.UNAUTHORIZED.value(),
                ex.getErrorCode(),
                ex.getExplanation(),
                ex.getAdditionalInfo());
        return new ResponseEntity<>(new ApiErrorResponse(errorResponse),HttpStatus.UNAUTHORIZED);
    }


    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadJwtTokenException(BadCredentialsException ex) {
        ex.printStackTrace();
        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage(),
                HttpStatus.UNAUTHORIZED.value(),
                ApplicationErrorCode.UNAUTHORIZED_ERROR,
                "Bad JWT Token",
                Collections.emptyMap());
        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFoundException(NotFoundException ex) {
        ex.printStackTrace();
        ErrorResponse errorResponse = new ErrorResponse(
                ex.getCustomMessage(),
                HttpStatus.NOT_FOUND.value(),
                ex.getErrorCode(),
                ex.getExplanation(),
                ex.getAdditionalInfo());
        return new ResponseEntity<>(new ApiErrorResponse(errorResponse), HttpStatus.NOT_FOUND);
    }


    @ExceptionHandler(ResponseParsingException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseParsingException(ResponseParsingException ex) {
        ex.printStackTrace();
        ErrorResponse errorResponse = new ErrorResponse(
                ex.getCustomMessage(),
                HttpStatus.BAD_REQUEST.value(),
                ex.getErrorCode(),
                ex.getExplanation(),
                ex.getAdditionalInfo());
        return new ResponseEntity<>(new ApiErrorResponse(errorResponse), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ApiErrorResponse> handleCustomException(CustomException ex) {
        ex.printStackTrace();
        ErrorResponse errorResponse = new ErrorResponse(
                ex.getCustomMessage(),
                HttpStatus.BAD_REQUEST.value(),
                ex.getErrorCode(),
                ex.getExplanation(),
                ex.getAdditionalInfo());
        return new ResponseEntity<>(new ApiErrorResponse(errorResponse), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleException(Exception ex) {
        ex.printStackTrace();
        ErrorResponse errorResponse = new ErrorResponse(
                "Internal server error",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ApplicationErrorCode.GENERIC_ERROR,
                ex.getMessage(),
                Collections.emptyMap());
        return new ResponseEntity<>(new ApiErrorResponse(errorResponse), HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @MessageExceptionHandler(Exception.class)
    @SendToUser("/queue/errors")
    public ApiErrorResponse handleWebSocketException(Exception ex) {
        logger.error("Exception during WebSocket processing", ex);
        ErrorResponse errorResponse = new ErrorResponse(
                "WebSocket internal server error",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ApplicationErrorCode.GENERIC_ERROR,
                ex.getMessage(),
                Collections.emptyMap());
        return new ApiErrorResponse(errorResponse);
    }
}
