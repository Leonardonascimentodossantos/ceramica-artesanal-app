package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.EnderecoFornecedor;

public class EnderecoFornecedorDAO {
    public List<EnderecoFornecedor> listarEnderecosPorFornecedor(int idFornecedor) {
        List<EnderecoFornecedor> lista = new ArrayList<>();

        String sql = """
        SELECT e.id, e.cep, e.estado, e.cidade, e.rua, e.numero, e.complemento
        FROM endereco_fornecedor e
        JOIN fornecedor f ON f.id = e.fornecedor_id
        WHERE e.fornecedor_id = ?
    """;

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idFornecedor);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                EnderecoFornecedor e = new EnderecoFornecedor();
                e.setId(rs.getInt("id"));
                e.setCep(rs.getString("cep"));
                e.setEstado(rs.getString("estado"));
                e.setCidade(rs.getString("cidade"));
                e.setRua(rs.getString("rua"));
                e.setNumero(rs.getString("numero"));
                e.setComplemento(rs.getString("complemento"));

                lista.add(e);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar endereços do fornecedor!");
        }
        return lista;
    }
    
    public void inserir(int fornecedorId, EnderecoFornecedor e) {

        String sql = "INSERT INTO endereco_fornecedor (cep, estado, cidade, rua, numero, complemento, fornecedor_id) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, e.getCep());
            stmt.setString(2, e.getEstado());
            stmt.setString(3, e.getCidade());
            stmt.setString(4, e.getRua());
            stmt.setString(5, e.getNumero());
            stmt.setString(6, e.getComplemento());
            stmt.setInt(7, fornecedorId);

            stmt.executeUpdate();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public void excluirPorFornecedor(int idFornecedor) {
        String sql = "DELETE FROM endereco_fornecedor WHERE fornecedor_id=?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idFornecedor);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
