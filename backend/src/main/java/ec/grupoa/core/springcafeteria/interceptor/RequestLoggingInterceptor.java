package ec.grupoa.core.springcafeteria.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    // ------- Toma el tiempo de inicio y registra el endpoint -------
    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        // Guardar el tiempo de inicio de la solicitud como atributo en el request
        req.setAttribute("t0", System.currentTimeMillis());

        // Imprimir el método HTTP y la URI de la solicitud
        System.out.println("preHandle: " + req.getMethod() + " " + req.getRequestURI());
        return true;
    }

    // ------- Cuánto tarda en responder y registra el status http --------
    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse resp, Object handler, Exception ex){
        // parseo el tiempo de inicio de la solicitud a long
        Long t0 = (Long) req.getAttribute("t0");
        // controlar si el t0 es null, si no
        // calcular el tiempo de respuesta
        Long elapsed = (t0 == null) ? -1 : (System.currentTimeMillis() - t0);
        System.out.println("afterCompletion -> status: " + resp.getStatus() + " tiempo: " + elapsed + "ms");
    }

}
