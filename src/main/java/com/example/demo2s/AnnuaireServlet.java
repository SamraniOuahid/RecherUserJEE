package com.example.demo2s;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;

@WebServlet("/annuaire")
public class AnnuaireServlet extends HttpServlet {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/servlet";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String nomRecherche = req.getParameter("nom");

        out.println("<html><body>");
        out.println("<h2>Résultats pour : " + nomRecherche + "</h2>");

        String sql = "SELECT name, phone FROM Annuaire WHERE name LIKE ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nomRecherche + "%");
            try(ResultSet rs = stmt.executeQuery()) {
                boolean trouve = false;
                while (rs.next()) {
                    trouve = true;
                    String name = rs.getString("name");
                    String phone = rs.getString("phone");
                    out.println("<p>Nom : " + name + ", Téléphone : " + phone + "</p>");
                }
                if (!trouve) {
                    out.println("<p>Aucun résultat trouvé.</p>");
                }
            }
        } catch (SQLException e) {
            out.println("<p>Erreur de base de données : " + e.getMessage() + "</p>");
        }
        out.println("<a href='index.html'>Retour à la recherche</a>");
        out.println("</body></html>");
    }

    @Override
    public void init() throws ServletException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Pour MySQL
        } catch (ClassNotFoundException e) {
            throw new ServletException("Driver JDBC non trouvé.", e);
        }
    }
}