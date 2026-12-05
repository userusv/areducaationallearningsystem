package com.areducation.filter;

import com.areducation.model.User;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = "/teacher/*")
public class TeacherFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest =
                (HttpServletRequest) request;

        HttpServletResponse httpResponse =
                (HttpServletResponse) response;

        HttpSession session =
                httpRequest.getSession(false);

        User user = null;

        if (session != null) {
            Object object = session.getAttribute("user");

            if (object instanceof User) {
                user = (User) object;
            }
        }

        if (user == null
                || !"TEACHER".equals(user.getRole())) {

            httpResponse.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Teacher access required."
            );

            return;
        }

        chain.doFilter(request, response);
    }
}
