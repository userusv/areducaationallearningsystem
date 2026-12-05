package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Course;
import com.areducation.model.User;
import com.areducation.service.CourseService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/teacher/course/edit")
public class TeacherCourseEditServlet extends HttpServlet {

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

            int courseId = Integer.parseInt(
                    request.getParameter("id")
            );

            Course course =
                    courseService.getCourse(courseId);

            if (course == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Course not found."
                );
                return;
            }

            if (course.getTeacherId()
                    != user.getUserId()) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not authorized to edit this course."
                );
                return;
            }

            request.setAttribute(
                    "course",
                    course
            );

            request.getRequestDispatcher(
                    "/teacher/course-edit.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid course ID."
            );

        } catch (ValidationException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to load course.",
                    e
            );
        }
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

        String idParameter =
                request.getParameter("courseId");

        try {

            int courseId =
                    Integer.parseInt(idParameter);

            String title =
                    request.getParameter("title");

            String subject =
                    request.getParameter("subject");

            String description =
                    request.getParameter("description");

            String status =
                    request.getParameter("status");

            courseService.updateCourse(
                    courseId,
                    title,
                    description,
                    subject,
                    status,
                    user.getUserId()
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/teacher/course?id="
                    + courseId
            );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid course ID."
            );

        } catch (ValidationException e) {

            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            try {
                int courseId =
                        Integer.parseInt(idParameter);

                Course course =
                        courseService.getCourse(courseId);

                request.setAttribute(
                        "course",
                        course
                );

            } catch (Exception ignored) {
                // Keep the validation error visible.
            }

            request.getRequestDispatcher(
                    "/teacher/course-edit.jsp"
            ).forward(request, response);

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to update course.",
                    e
            );
        }
    }
}
