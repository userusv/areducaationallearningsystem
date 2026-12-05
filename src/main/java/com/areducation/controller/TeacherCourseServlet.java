package com.areducation.controller;

import com.areducation.model.Course;
import com.areducation.model.Lesson;
import com.areducation.model.User;
import com.areducation.service.CourseService;
import com.areducation.service.LessonService;
import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/teacher/course")
public class TeacherCourseServlet extends HttpServlet {

    private CourseService courseService;
    private LessonService lessonService;

    @Override
    public void init() {
        courseService = new CourseService();
        lessonService = new LessonService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String idParameter = request.getParameter("id");

            if (idParameter == null || idParameter.trim().isEmpty()) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Course ID is required."
                );
                return;
            }

            int courseId = Integer.parseInt(idParameter);

            Course course = courseService.getCourse(courseId);

            if (course == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Course not found."
                );
                return;
            }

            HttpSession session = request.getSession(false);

            if (session == null) {
                response.sendRedirect(
                        request.getContextPath() + "/login.jsp"
                );
                return;
            }

            User user = (User) session.getAttribute("user");

            if (user == null) {
                response.sendRedirect(
                        request.getContextPath() + "/login.jsp"
                );
                return;
            }

            if (course.getTeacherId() != user.getUserId()) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not authorized to manage this course."
                );
                return;
            }

            List<Lesson> lessons =
                    lessonService.getLessonsByCourse(courseId);

            request.setAttribute("course", course);
            request.setAttribute("lessons", lessons);

            request.getRequestDispatcher(
                    "/teacher/course.jsp"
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
}
