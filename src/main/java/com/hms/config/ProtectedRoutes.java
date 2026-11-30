package com.hms.config;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.regex.Pattern;

/** Match methods as Flask's router does before running login_required. */
public final class ProtectedRoutes {
    private ProtectedRoutes() {}
    private record Route(Pattern path, Set<String> methods) {}
    private static Route route(String path,String... methods) { return new Route(Pattern.compile(path),Set.of(methods)); }
    private static final List<Route> ROUTES=List.of(
        route("/patients","GET","HEAD","POST"),route("/bookings","GET","HEAD"),
        route("/edit/[^/]+","GET","HEAD","POST"),route("/delete/[^/]+","GET","HEAD","POST"),
        route("/logout","GET","HEAD"),route("/details","GET","HEAD"),route("/search","GET","HEAD","POST"),
        route("/beds","GET","HEAD"),route("/beds/add","GET","HEAD","POST"),
        route("/admissions","GET","HEAD"),route("/admissions/add","GET","HEAD","POST"),
        route("/admissions/discharge/[0-9]+","POST"),route("/medicines","GET","HEAD"),
        route("/medicines/add","GET","HEAD","POST"),route("/prescriptions","GET","HEAD"),
        route("/prescriptions/add","GET","HEAD","POST"),route("/labtests","GET","HEAD"),
        route("/labtests/add","GET","HEAD","POST"),route("/labreports","GET","HEAD"),
        route("/labreports/add","GET","HEAD","POST"),route("/bills","GET","HEAD"),
        route("/bills/add","GET","HEAD","POST"),route("/bills/view/[0-9]+","GET","HEAD")
    );
    public static boolean matches(HttpServletRequest request) {
        return ROUTES.stream().anyMatch(r -> r.methods.contains(request.getMethod()) && r.path.matcher(request.getServletPath().isEmpty() ? request.getRequestURI() : request.getServletPath()).matches());
    }
}
