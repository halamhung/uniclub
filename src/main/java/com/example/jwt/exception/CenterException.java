package com.example.jwt.exception;

import com.example.jwt.response.BaseResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class CenterException  {
    @ExceptionHandler(exception = {RuntimeException.class}) //đăng ký exception để xử lý
    public ResponseEntity<?> handleException() {
        BaseResponse baseResponse = new BaseResponse();
        baseResponse.setCode(500);
        baseResponse.setMessage("lỗi logic code");

        return ResponseEntity.ok(baseResponse);
    }
}
