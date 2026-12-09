package com.mailassistant.be;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Backend'e yalnızca BFF erişebilir. Paylaşılan anahtar tanımlı değilse hiçbir istek kabul edilmez.
 * Canlıda buna ek olarak ağ kısıtı veya mTLS önerilir.
 */
@Component
public class InternalApiKeyFilter extends OncePerRequestFilter {
    private final byte[] expected;

    public InternalApiKeyFilter(AppProperties props) {
        String key = props.internal().apiKey();
        this.expected = key == null || key.isBlank() ? null : key.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String given = req.getHeader("X-Internal-Api-Key");
        boolean ok = expected != null
                && given != null
                && MessageDigest.isEqual(expected, given.getBytes(StandardCharsets.UTF_8));
        if (!ok) {
            res.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        chain.doFilter(req, res);
    }
}
