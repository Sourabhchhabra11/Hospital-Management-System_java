package com.hms.config;
import com.hms.dto.CurrentUser;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.*;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class ViewConfig implements WebMvcConfigurer {
    private final org.springframework.beans.factory.ObjectProvider<org.thymeleaf.spring6.SpringTemplateEngine> templates;
    public ViewConfig(org.springframework.beans.factory.ObjectProvider<org.thymeleaf.spring6.SpringTemplateEngine> templates) { this.templates=templates; }
    @Override public void addArgumentResolvers(java.util.List<org.springframework.web.method.support.HandlerMethodArgumentResolver> resolvers) { resolvers.add(new FlaskFormResolver()); }
    @Override public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override public void postHandle(HttpServletRequest request,HttpServletResponse response,Object handler,ModelAndView view) {
                if (view==null || view.getViewName()==null || view.getViewName().startsWith("redirect:")) return;
                FlaskSession session=FlaskSession.of(request);
                if(session==null) return;
                view.addObject("current_user",CurrentUser.from(session.user()));
                // edit.html never calls get_flashed_messages in the original.
                if(view.getViewName().equals("add_prescription")) {
                    var context=new org.thymeleaf.context.Context(java.util.Locale.ROOT,view.getModel());
                    view.addObject("medicineOptionsHtml",templates.getObject().process("medicine_options",context));
                }
                if(!view.getViewName().equals("edit")) view.addObject("messages",session.consumeMessages());
            }
        });
    }
}
