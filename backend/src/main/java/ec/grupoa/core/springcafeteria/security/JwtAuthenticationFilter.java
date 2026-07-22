package ec.grupoa.core.springcafeteria.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

// Filtro simplificado para validar presencia de token (en header o query param)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        } else {
            // Intenta obtenerlo de query param
            token = request.getParameter("token");
        }

        // Validación simplificada: En un entorno real, aquí se verificaría la firma del JWT
        if (token != null && !token.isEmpty() && !"null".equals(token)) {
            // Asignamos ROLE_USER para que el usuario sea reconocido y autorizado
            var authorities = new ArrayList<org.springframework.security.core.authority.SimpleGrantedAuthority>();
            authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"));
            
            UsernamePasswordAuthenticationToken auth = 
                new UsernamePasswordAuthenticationToken(token, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        filterChain.doFilter(request, response);
    }
}
