package com.gestion.servlet;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;

/**
 * Applique UTF-8 sur TOUTES les requetes entrantes et reponses sortantes
 * avant qu'elles n'arrivent dans les servlets. Sans ca : les accents des
 * formulaires POST sont des "?" ou des caracteres illisibles.
 *
 * Execute systematiquement en 1er (declare en tete de web.xml).
 */
@WebFilter(filterName = "EncodingFilter", urlPatterns = {"/*"})
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";
    private boolean forceEncoding = true;

    @Override
    public void init(FilterConfig fc) {
        String enc = fc.getInitParameter("encoding");
        String force = fc.getInitParameter("forceEncoding");
        if (enc != null)   this.encoding = enc;
        if (force != null) this.forceEncoding = Boolean.parseBoolean(force);
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        if (forceEncoding || req.getCharacterEncoding() == null) {
            req.setCharacterEncoding(encoding);
        }
        resp.setCharacterEncoding(encoding);
        resp.setContentType("text/html; charset=" + encoding);
        chain.doFilter(req, resp);
    }

    @Override
    public void destroy() {
        // rien a nettoyer
    }
}
