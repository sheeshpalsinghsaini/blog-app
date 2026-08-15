package com.intelligence.learning.security;

import com.intelligence.learning.entity.UserEntity;
import com.intelligence.learning.model.enums.Role;
import com.intelligence.learning.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;


@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String token = request.getHeader("Authorization");
        log.debug("JWT Token: {}", token);

        if (token != null && token.startsWith("Bearer ")) {

            // process
            String tokenValue = token.substring(7); // taking token starting from index 7 to remove "Bearer "
            if (jwtService.isAccessToken(tokenValue)){
                Jws<Claims> claimsJws = jwtService.parseAccessToken(tokenValue);
                Claims payload = claimsJws.getPayload();
                String userId = payload.getSubject();
                UserEntity userEntity = userRepository.findById(Long.parseLong(userId))
                        .orElseThrow(() -> new UsernameNotFoundException("User not found with given token"));
                if(userEntity.getEnabled()){
                    Role role = userEntity.getRole();
                    List<GrantedAuthority> authorities = ( role == null ) ? List.of() :
                            List.of(new SimpleGrantedAuthority(role.name()));

                    // authentication security mechanism me set karna hoga
                    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                            new UsernamePasswordAuthenticationToken(userEntity, null, authorities);
                    // set authentication in security context
                    usernamePasswordAuthenticationToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                }
            }
        }



        filterChain.doFilter(request, response);
    }
}
