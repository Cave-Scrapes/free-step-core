package com.cavescrapes.fscore.customer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cavescrapes.fscore.bff.BastionOAuthClient;
import com.cavescrapes.fscore.bff.BastionAuthClient;
import com.cavescrapes.fscore.bff.BffSessionStore;
import jakarta.servlet.http.HttpSession;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;

class CustomerAuthControllerTest {

    @Test
    void storesTokensServerSideAndSetsOnlyOpaqueSecureCookie() {
        BastionOAuthClient bastion = mock(BastionOAuthClient.class);
        when(bastion.buildAuthorizationUri(anyString(), anyString()))
                .thenAnswer(invocation -> URI.create(
                        "https://bastion.example/oauth2/authorize?state="
                                + invocation.getArgument(0)
                                + "&code_challenge="
                                + invocation.getArgument(1)));
        when(bastion.exchangeCode(eq("one-time-code"), anyString()))
                .thenReturn(new BastionOAuthClient.OAuthTokenPair("access-secret", "refresh-secret", 900));
        BffSessionStore store = new BffSessionStore(
                Clock.fixed(Instant.parse("2026-12-13T00:00:00Z"), ZoneOffset.UTC)
        );
        CustomerAuthController controller = new CustomerAuthController(
                bastion,
                mock(BastionAuthClient.class),
                store,
                "https://freestep.app/",
                "Strict"
        );

        MockHttpServletRequest loginRequest = new MockHttpServletRequest();
        ResponseEntity<Void> startResponse = controller.login(loginRequest);
        URI authorizationUri = startResponse.getHeaders().getLocation();
        String state = UriComponentsBuilder.fromUri(authorizationUri)
                .build()
                .getQueryParams()
                .getFirst("state");
        HttpSession loginSession = loginRequest.getSession(false);
        assertNotNull(loginSession);

        MockHttpServletRequest callbackRequest = new MockHttpServletRequest();
        callbackRequest.setSession((MockHttpSession) loginSession);
        ResponseEntity<Void> callbackResponse = controller.callback(
                "one-time-code",
                state,
                callbackRequest
        );

        String cookies = String.join("\n", callbackResponse.getHeaders().get(HttpHeaders.SET_COOKIE));
        assertTrue(cookies.contains("__Host-Http-FS_SESSION="));
        assertTrue(cookies.contains("HttpOnly"));
        assertTrue(cookies.contains("Secure"));
        assertTrue(cookies.contains("SameSite=Strict"));
        assertFalse(cookies.contains("access-secret"));
        assertFalse(cookies.contains("refresh-secret"));
        assertTrue(store.find(extractSessionId(cookies)).isPresent());
        verify(bastion).exchangeCode(eq("one-time-code"), anyString());
    }

    private static String extractSessionId(String cookies) {
        String cookie = java.util.Arrays.stream(cookies.split("\\n"))
                .filter(value -> value.startsWith("__Host-Http-FS_SESSION="))
                .findFirst()
                .orElseThrow();
        return cookie.substring("__Host-Http-FS_SESSION=".length(), cookie.indexOf(';'));
    }
}
