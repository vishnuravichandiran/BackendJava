package com.assignment.java;


import java.io.IOException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/StudentServlet")
public class StudentServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setMaxInactiveInterval(-1); 

        session.setAttribute("id", request.getParameter("id"));
        session.setAttribute("name", request.getParameter("name"));
        session.setAttribute("course", request.getParameter("course"));

        response.sendRedirect("ProfileServlet");
    }
}