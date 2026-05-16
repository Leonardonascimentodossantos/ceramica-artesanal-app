package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.ContatoFornecedor;

public class ContatoFornecedorDAO {
    public List<ContatoFornecedor> listarContatosPorFornecedor(int idFornecedor) {
        List<ContatoFornecedor> lista = new ArrayList<>();

        String sql = """
        SELECT cf.id, cf.numero
        FROM contato_fornecedor cf
        JOIN fornecedor f ON f.id = cf.fornecedor_id
        WHERE cf.fornecedor_id = ?
    """;

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idFornecedor);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ContatoFornecedor c = new ContatoFornecedor();
                c.setId(rs.getInt("id"));
                c.setNumero(rs.getString("numero"));

                lista.add(c);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar contatos do fornecedor!");
        }
        return lista;
    }

    public void inserir(int fornecedorId, ContatoFornecedor c) {

        String sql = "INSERT INTO contato_fornecedor (numero, fornecedor_id) VALUES (?, ?)";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, c.getNumero());
            stmt.setInt(2, fornecedorId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void excluirPorFornecedor(int idFornecedor) {
        String sql = "DELETE FROM contato_fornecedor WHERE fornecedor_id=?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idFornecedor);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
