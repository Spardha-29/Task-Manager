    package com.example.taskmanager.exception;

    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.ExceptionHandler;
    import org.springframework.web.bind.annotation.RestControllerAdvice;

    import java.nio.file.AccessDeniedException;
    import java.time.LocalDateTime;

    @RestControllerAdvice
    public class GlobalExceptionHandler {

        @ExceptionHandler(TaskNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleTasksNotFound(TaskNotFoundException ex){
            ErrorResponse error= new ErrorResponse(LocalDateTime.now(),HttpStatus.NOT_FOUND.value(),ex.getMessage());

            return new ResponseEntity<>(error,HttpStatus.NOT_FOUND);
        }

        @ExceptionHandler(InvalidFileFormatException.class)
        public ResponseEntity<ErrorResponse> handleInvalidFileFormat(InvalidFileFormatException ex){
            ErrorResponse error= new ErrorResponse(LocalDateTime.now(),HttpStatus.BAD_REQUEST.value(),ex.getMessage());

            return new ResponseEntity<>(error,HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleAllExceptions(Exception ex){
            ErrorResponse error= new ErrorResponse(LocalDateTime.now(),HttpStatus.INTERNAL_SERVER_ERROR.value(),ex.getMessage());

            return new ResponseEntity<>(error,HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex){

            ErrorResponse errorResponse=new ErrorResponse(LocalDateTime.now(),HttpStatus.FORBIDDEN.value(),ex.getMessage());
            return  new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
        }
    }
