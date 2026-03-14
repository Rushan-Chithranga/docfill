package com.doceditor.controller;

import com.doceditor.model.ProcessingResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ProcessingResult> handleMaxSize(MaxUploadSizeExceededException e) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(
                ProcessingResult.builder()
                        .success(false)
                        .message("File too large. Maximum upload size is 50MB.")
                        .errors(List.of(e.getMessage()))
                        .build());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProcessingResult> handleIllegalArg(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(
                ProcessingResult.builder()
                        .success(false)
                        .message(e.getMessage())
                        .build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProcessingResult> handleGeneral(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ProcessingResult.builder()
                        .success(false)
                        .message("Unexpected error: " + e.getMessage())
                        .errors(List.of(e.getClass().getSimpleName() + ": " + e.getMessage()))
                        .build());
    }
}
