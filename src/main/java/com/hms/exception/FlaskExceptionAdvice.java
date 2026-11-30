package com.hms.exception;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
@RestControllerAdvice
public class FlaskExceptionAdvice {
    private static final org.slf4j.Logger log=org.slf4j.LoggerFactory.getLogger(FlaskExceptionAdvice.class);
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<String> notFound() { return FlaskErrorController.page(404); }
    @ExceptionHandler({NoResourceFoundException.class,org.springframework.web.servlet.NoHandlerFoundException.class})
    public ResponseEntity<String> missingResource() { return FlaskErrorController.page(404); }
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<String> method(HttpRequestMethodNotSupportedException e) {
        var response=FlaskErrorController.page(405);
        var headers=new HttpHeaders();headers.putAll(response.getHeaders());
        if(e.getSupportedHttpMethods()!=null) headers.setAllow(e.getSupportedHttpMethods());
        return new ResponseEntity<>(response.getBody(),headers,response.getStatusCode());
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> error(Exception e) { log.error("Unhandled request failure",e); return FlaskErrorController.page(500); }
}
