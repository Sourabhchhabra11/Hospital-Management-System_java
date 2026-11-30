package com.hms.exception;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class FlaskErrorController implements ErrorController {
    @RequestMapping(value="/error",produces="text/html;charset=UTF-8")
    public ResponseEntity<String> error(HttpServletRequest request) {
        Object status=request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        return page(status instanceof Integer n ? n : 404);
    }
    public static ResponseEntity<String> page(int code) {
        String title,description;
        switch(code) {
            case 404 -> {title="Not Found";description="The requested URL was not found on the server. If you entered the URL manually please check your spelling and try again.";}
            case 405 -> {title="Method Not Allowed";description="The method is not allowed for the requested URL.";}
            case 400 -> {title="Bad Request";description="The browser (or proxy) sent a request that this server could not understand.";}
            default -> {code=500;title="Internal Server Error";description="The server encountered an internal error and was unable to complete your request. Either the server is overloaded or there is an error in the application.";}
        }
        String body="<!DOCTYPE HTML PUBLIC \"-//W3C//DTD HTML 3.2 Final//EN\">\n<title>"+code+" "+title+"</title>\n<h1>"+title+"</h1>\n<p>"+description+"</p>\n";
        return ResponseEntity.status(code).contentType(MediaType.parseMediaType("text/html;charset=UTF-8")).body(body);
    }
}
