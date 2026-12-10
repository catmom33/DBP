package com.dbp.web;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** 로그인이 필요한 경로에서 세션을 검사하고, 없으면 /login 으로 보낸다 */
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(LoginMember.SESSION_KEY) != null) {
            return true;
        }
        String next = "/spaces";
        if ("GET".equals(request.getMethod())) {
            next = request.getRequestURI();
            if (request.getQueryString() != null) {
                next += "?" + request.getQueryString();
            }
        }
        response.sendRedirect("/login?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8));
        return false;
    }
}
