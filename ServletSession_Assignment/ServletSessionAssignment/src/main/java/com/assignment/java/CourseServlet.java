package com.assignment.java;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/CourseServlet")
public class CourseServlet extends HttpServlet {
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		HttpSession session = request.getSession(false);
		if (session == null || session.getAttribute("course") == null) {
			response.sendRedirect("student.html");
			return;
		}

		response.setContentType("text/html;charset=UTF-8");
		response.setHeader("Cache-Control", "no-store");
		PrintWriter out = response.getWriter();
		String course = String.valueOf(session.getAttribute("course")).replace("&", "&amp;").replace("<", "&lt;")
				.replace(">", "&gt;");

		out.println("<h2>Selected Course: " + course + "</h2>");
		out.println("<a href='ProfileServlet'>Profile</a> | ");
		out.println("<a href='LogoutServlet'>Logout</a>");
	}
}