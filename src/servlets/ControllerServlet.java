package lab3.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Controller: принимает все запросы и решает, кто их обработает. */
public class ControllerServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean hasPoint = request.getParameter("x") != null
                && request.getParameter("y") != null
                && request.getParameter("r") != null;

        if (hasPoint) {
            // у AreaCheckServlet нет URL, поэтому обращаемся к нему по имени из web.xml
            getServletContext().getNamedDispatcher("AreaCheckServlet").forward(request, response);
        } else {
            request.getRequestDispatcher("/WEB-INF/form.jsp").forward(request, response);
        }
    }
}
