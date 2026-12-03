package com.example.jwt.response;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<BaseResponse> handleResponseStatusException(ResponseStatusException exception) {
        HttpStatusCode status = exception.getStatusCode();
        return errorResponse(status, exception.getReason() == null ? status.toString() : exception.getReason());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<BaseResponse> handleIllegalArgumentException(IllegalArgumentException exception) {
        return errorResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<BaseResponse> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException exception) {
        logger.warn("Uploaded file exceeds the configured size limit", exception);
        return errorResponse(HttpStatusCode.valueOf(413), "Tệp tải lên vượt quá dung lượng cho phép");
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<BaseResponse> handleIOException(IOException exception) {
        logger.error("Unable to process uploaded file", exception);
        return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Không thể xử lý tệp tải lên");
    }

    private ResponseEntity<BaseResponse> errorResponse(HttpStatusCode status, String message) {
        BaseResponse response = new BaseResponse();
        response.setCode(status.value());
        response.setMessage(message);
        return ResponseEntity.status(status).body(response);
    }
}
