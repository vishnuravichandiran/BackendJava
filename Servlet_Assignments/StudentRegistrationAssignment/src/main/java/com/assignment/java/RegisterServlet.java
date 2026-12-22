package com.assignment.java;
import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String name = request.getParameter("studentName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String course = request.getParameter("course");

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html><body>");
        out.println("<h2>Registration Successful</h2>");
        out.println("<table border='1' cellpadding='8'>");
        out.println("<tr><th>Student Name</th><td>" + escape(name) + "</td></tr>");
        out.println("<tr><th>Email</th><td>" + escape(email) + "</td></tr>");
        out.println("<tr><th>Phone Number</th><td>" + escape(phone) + "</td></tr>");
        out.println("<tr><th>Course</th><td>" + escape(course) + "</td></tr>");
        out.println("</table>");
        out.println("<br><a href='register.html'>Register another student</a>");
        out.println("</body></html>");
    }

   
    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}