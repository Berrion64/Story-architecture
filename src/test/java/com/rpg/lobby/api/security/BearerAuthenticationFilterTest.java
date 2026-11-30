package com.rpg.lobby.api.security;

import com.rpg.lobby.api.dto.ErrorResponse;
import com.rpg.lobby.application.port.TokenVerifier;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BearerAuthenticationFilterTest {
    @Test
    void filter_sansJeton_refuseAvec401() throws Exception {
        TokenVerifier verifier = mock(TokenVerifier.class);
        ContainerRequestContext request = mock(ContainerRequestContext.class);
        when(request.getHeaderString("Authorization")).thenReturn(null);
        BearerAuthenticationFilter filter = new BearerAuthenticationFilter(verifier);

        filter.filter(request);

        ArgumentCaptor<Response> response = ArgumentCaptor.forClass(Response.class);
        verify(request).abortWith(response.capture());
        assertThat(response.getValue().getStatus()).isEqualTo(401);
        ErrorResponse body = (ErrorResponse) response.getValue().getEntity();
        assertThat(body.error()).isEqualTo("NOT_AUTHENTICATED");
    }

    @Test
    void filter_jetonInvalide_refuseAvec401() throws Exception {
        TokenVerifier verifier = mock(TokenVerifier.class);
        ContainerRequestContext request = mock(ContainerRequestContext.class);
        when(request.getHeaderString("Authorization")).thenReturn("Bearer invalid-token");
        when(verifier.joueurPourJeton("invalid-token")).thenReturn(Optional.empty());
        BearerAuthenticationFilter filter = new BearerAuthenticationFilter(verifier);

        filter.filter(request);

        ArgumentCaptor<Response> response = ArgumentCaptor.forClass(Response.class);
        verify(request).abortWith(response.capture());
        assertThat(response.getValue().getStatus()).isEqualTo(401);
        ErrorResponse body = (ErrorResponse) response.getValue().getEntity();
        assertThat(body.error()).isEqualTo("NOT_AUTHENTICATED");
    }

    @Test
    void filter_jetonValide_placeLeJoueurDansLeSecurityContext() throws Exception {
        TokenVerifier verifier = mock(TokenVerifier.class);
        ContainerRequestContext request = mock(ContainerRequestContext.class);
        when(request.getHeaderString("Authorization")).thenReturn("Bearer valid-token");
        when(request.getSecurityContext()).thenReturn(new PlayerSecurityContext("p-7f3a", false));
        when(verifier.joueurPourJeton("valid-token")).thenReturn(Optional.of("p-91bc"));
        BearerAuthenticationFilter filter = new BearerAuthenticationFilter(verifier);

        filter.filter(request);

        ArgumentCaptor<SecurityContext> securityContext = ArgumentCaptor.forClass(SecurityContext.class);
        verify(request).setSecurityContext(securityContext.capture());
        assertThat(securityContext.getValue().getUserPrincipal().getName()).isEqualTo("p-91bc");
    }
}
