package com.hms.config;
import com.hms.dto.FormData;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import org.springframework.core.MethodParameter;
import org.springframework.http.*;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.*;

/** Flask request.form excludes query parameters and file parts. */
public class FlaskFormResolver implements HandlerMethodArgumentResolver {
    @Override public boolean supportsParameter(MethodParameter parameter) {return parameter.getParameterType()==FormData.class;}
    @Override public Object resolveArgument(MethodParameter parameter,ModelAndViewContainer container,
            NativeWebRequest web,WebDataBinderFactory binder) throws Exception {
        HttpServletRequest request=web.getNativeRequest(HttpServletRequest.class);
        var values=new LinkedMultiValueMap<String,String>();
        String type=request.getContentType();
        if(type!=null && MediaType.parseMediaType(type).isCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED)) {
            values.addAll(new FormHttpMessageConverter().read(null,new ServletServerHttpRequest(request)));
        } else if(type!=null && type.toLowerCase(java.util.Locale.ROOT).startsWith("multipart/form-data")) {
            for(var part:request.getParts()) if(part.getSubmittedFileName()==null) {
                String value=new String(part.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
                values.add(part.getName(),value);
            }
        }
        return new FormData(values);
    }
}
