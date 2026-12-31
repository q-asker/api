package com.icc.qasker.inbound.filter;

import com.icc.qasker.domain.auth.usecase.AuthenticateUseCase;
import com.icc.qasker.domain.auth.usecase.AuthenticateUseCase.AuthenticatedUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

public class JwtTokenAuthenticationFilter extends BasicAuthenticationFilter {

  private static final String BEARER_PREFIX = "Bearer ";
  private final AuthenticateUseCase authenticateUseCase;

  public JwtTokenAuthenticationFilter(
      AuthenticationManager authManager, AuthenticateUseCase authenticateUseCase) {
    super(authManager);
    this.authenticateUseCase = authenticateUseCase;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws IOException, ServletException {

    String authorizationHeader = request.getHeader("Authorization");
    if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
      chain.doFilter(request, response);
      return;
    }
    String accessToken = authorizationHeader.substring(BEARER_PREFIX.length());

    Authentication existing = SecurityContextHolder.getContext().getAuthentication();
    if (existing != null && existing.isAuthenticated()) {
      chain.doFilter(request, response);
      return;
    }

    AuthenticatedUser user =
        authenticateUseCase.invoke(new AuthenticateUseCase.Input(accessToken)).user().orElse(null);
    if (user == null) {
      chain.doFilter(request, response);
      return;
    }

    var authorities = List.of(new SimpleGrantedAuthority(user.role()));
    UsernamePasswordAuthenticationToken authentication =
        new UsernamePasswordAuthenticationToken(user.userId(), null, authorities);
    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
    SecurityContextHolder.getContext().setAuthentication(authentication);
    chain.doFilter(request, response);
  }
}
