package com.login.java;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    
    private static final Map<String, String> USERS = Map.of(
            "student1", "pass123",
            "student2", "java456");

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username != null && password != null
                && password.equals(USERS.get(username))) {

            HttpSession session = request.getSession();
            request.changeSessionId();   // prevents session fixation
            session.setAttribute("username", username);
            response.sendRedirect("WelcomeServlet");

        } else {
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<h3 style='color:red'>Invalid username or password</h3>");
            out.println("<a href='login.html'>Try again</a>");
        }
    }
}