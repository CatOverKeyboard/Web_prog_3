package lab3.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lab3.model.AreaChecker;
import lab3.model.CheckResult;
import lab3.model.PointParser;
import lab3.model.ResultsBean;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;

/** Проверяет точку, сохраняет результат в bean и формирует HTML-страницу. */
public class AreaCheckServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        CheckResult result;
        try {
            result = check(request);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writePage(request, response, "Ошибка", "<p class=\"miss\">" + e.getMessage() + "</p>");
            return;
        }

        getResults(request.getSession()).add(result);

        String body = "<table>"
                + "<tr><th>X</th><td>" + result.getX() + "</td></tr>"
                + "<tr><th>Y</th><td>" + result.getY() + "</td></tr>"
                + "<tr><th>R</th><td>" + result.getR() + "</td></tr>"
                + "</table>"
                + (result.isHit()
                    ? "<p class=\"hit\">Точка попала в область</p>"
                    : "<p class=\"miss\">Точка не попала в область</p>");
        writePage(request, response, "Результат проверки", body);
    }

    private CheckResult check(HttpServletRequest request) {
        if (request.getParameterValues("r").length != 1) {
            throw new IllegalArgumentException("Нужно выбрать только один R");
        }
        String xText = request.getParameter("x");
        String yText = request.getParameter("y");
        boolean click = request.getParameter("click") != null;

        BigDecimal x = click ? PointParser.parseClick(xText, "X") : PointParser.parseX(xText);
        BigDecimal y = click ? PointParser.parseClick(yText, "Y") : PointParser.parseY(yText);
        BigDecimal r = PointParser.parseR(request.getParameter("r"));
        return new CheckResult(x, y, r, AreaChecker.isHit(x, y, r));
    }

    /** Берёт bean из сессии; если его ещё нет, создаёт. */
    private ResultsBean getResults(HttpSession session) {
        synchronized (session.getId().intern()) {
            ResultsBean results = (ResultsBean) session.getAttribute("results");
            if (results == null) {
                results = new ResultsBean();
                session.setAttribute("results", results);
            }
            return results;
        }
    }

    private void writePage(HttpServletRequest request, HttpServletResponse response,
                           String title, String body) throws IOException {
        String root = request.getContextPath();
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"ru\"><head><meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">");
        out.println("<title>" + title + "</title>");
        out.println("<link rel=\"stylesheet\" href=\"" + root + "/static/style.css\">");
        out.println("</head><body><main class=\"result\"><section>");
        out.println("<h1>" + title + "</h1>");
        out.println(body);
        out.println("<p><a href=\"" + root + "/controller\">Новая проверка</a></p>");
        out.println("</section></main></body></html>");
    }
}
