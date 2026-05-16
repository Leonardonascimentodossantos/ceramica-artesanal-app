package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.Categoria;

public class CategoriaDAO {
    public List<Categoria> getCategoria(String tipoCategoria) {

        String sql = "SELECT * FROM categoria WHERE tipo LIKE ?";

        List<Categoria> listaCategorias = new ArrayList<>();

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + tipoCategoria + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Categoria categoria = new Categoria();

                categoria.setId(rs.getInt("id"));
                categoria.setTipo(rs.getString("tipo"));

                listaCategorias.add(categoria);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar fornecedores!");
        }

        return listaCategorias;
    }
}
