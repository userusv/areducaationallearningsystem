package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.User;
import com.areducation.service.CourseService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/teacher/course/create")
public class TeacherCourseCreateServlet extends HttpServlet {

    private CourseService courseService;

    @Override
    public void init() {
        courseService = new CourseService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/teacher/course-create.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        User user = (User) session.getAttribute(
                "loggedInUser"
        );

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {

            String title =
                    request.getParameter("title");

            String subject =
                    request.getParameter("subject");

            String description =
                    request.getParameter("description");

            String status =
                    request.getParameter("status");

            int courseId = courseService.createCourse(
                    title,
                    description,
                    subject,
                    user.getUserId(),
                    status
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/teacher/course?id="
                    + courseId
            );

        } catch (ValidationException e) {

            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            request.setAttribute(
                    "title",
                    request.getParameter("title")
            );

            request.setAttribute(
                    "subject",
                    request.getParameter("subject")
            );

            request.setAttribute(
                    "description",
                    request.getParameter("description")
            );

            request.setAttribute(
                    "status",
                    request.getParameter("status")
            );

            request.getRequestDispatcher(
                    "/teacher/course-create.jsp"
            ).forward(request, response);

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to create course.",
                    e
            );
        }
    }
}
