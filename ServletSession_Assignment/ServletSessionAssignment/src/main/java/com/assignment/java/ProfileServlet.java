package com.assignment.java;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/ProfileServlet")
public class ProfileServlet extends HttpServlet {
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		HttpSession session = request.getSession(false);
		if (session == null || session.getAttribute("id") == null) {
			response.sendRedirect("student.html");
			return;
		}

		response.setContentType("text/html;charset=UTF-8");
		response.setHeader("Cache-Control", "no-store");
		PrintWriter out = response.getWriter();
		out.println("<h2>Student Profile</h2>");
		out.println("<p>ID: " + escape(session.getAttribute("id")) + "</p>");
		out.println("<p>Name: " + escape(session.getAttribute("name")) + "</p>");
		out.println("<a href='CourseServlet'>View Course</a> | ");
		out.println("<a href='LogoutServlet'>Logout</a>");
	}

	private String escape(Object value) {
		return String.valueOf(value).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}