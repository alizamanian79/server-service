package com.app.server.exception;

import com.github.mfathi91.time.PersianDate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Date;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalException {

    // Conflict exception
    @ExceptionHandler(AppConflicException.class)
    public ResponseEntity<?> handleAppConflicException(AppConflicException e) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .message(e.getMessage() !=null ? e.getMessage() : "تداخل در سیستم")
                .details(e.getDetails() != null ? e.getDetails() : "در پردازش درخواست شما تعارضی به وجود آمده است.")
                .status(HttpStatus.CONFLICT.value())
                .timestamp(PersianDate.now())
                .build();
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }


    @ExceptionHandler(AppUnAuthorizedException.class)
    public ResponseEntity<?> handleUnAuthorizedException(AppUnAuthorizedException e) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .message(e.getMessage() !=null ? e.getMessage() : "نام کاربری یا رمز عبور صحیح نمیباشد")
                .details(e.getDetails() != null ? e.getDetails() : "به صفحه احراز هویت مراجعه نمایید و مجدد احراز هویت کنید.")
                .status(HttpStatus.CONFLICT.value())
                .timestamp(PersianDate.now())
                .build();
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    // Badrequest exception
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationExceptions(MethodArgumentNotValidException ex) {

        String messages = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .distinct()
                .collect(Collectors.joining(" ، "));

        ErrorResponse errorResponse = ErrorResponse.builder()
                .message("درخواست نامعتبر است.")
                .details(messages)
                .status(HttpStatus.BAD_REQUEST.value())
                .timestamp(PersianDate.now())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }


}
