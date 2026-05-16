package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.EnderecoCliente;

public class EnderecoClienteDAO {

    public List<EnderecoCliente> listarEnderecosPorCliente(int idCliente) {
        List<EnderecoCliente> lista = new ArrayList<>();

        String sql = """
        SELECT e.id, e.cep, e.estado, e.cidade, e.rua, e.numero, e.complemento
        FROM endereco_cliente e
        JOIN cliente c ON c.id = e.cliente_id
        WHERE e.cliente_id = ?
    """;

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                EnderecoCliente e = new EnderecoCliente();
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
            JOptionPane.showMessageDialog(null, "Erro ao buscar endereços do cliente!");
        }
        return lista;
    }

    public void inserir(int clienteId, EnderecoCliente e) {

        String sql = "INSERT INTO endereco_cliente (cep, estado, cidade, rua, numero, complemento, cliente_id) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, e.getCep());
            stmt.setString(2, e.getEstado());
            stmt.setString(3, e.getCidade());
            stmt.setString(4, e.getRua());
            stmt.setString(5, e.getNumero());
            stmt.setString(6, e.getComplemento());
            stmt.setInt(7, clienteId);

            stmt.executeUpdate();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public void excluirPorCliente(int idCliente) {
        String sql = "DELETE FROM endereco_cliente WHERE cliente_id=?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
