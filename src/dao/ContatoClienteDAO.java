package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.ContatoCliente;

public class ContatoClienteDAO {

    public List<ContatoCliente> listarContatosPorCliente(int idCliente) {
        List<ContatoCliente> lista = new ArrayList<>();

        String sql = """
        SELECT cc.id, cc.numero
        FROM contato_cliente cc
        JOIN cliente c ON c.id = cc.cliente_id
        WHERE cc.cliente_id = ?
    """;

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ContatoCliente c = new ContatoCliente();
                c.setId(rs.getInt("id"));
                c.setNumero(rs.getString("numero"));

                lista.add(c);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar contatos do cliente!");
        }
        return lista;
    }

    public void inserir(int clienteId, ContatoCliente c) {

        String sql = "INSERT INTO contato_cliente (numero, cliente_id) VALUES (?, ?)";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, c.getNumero());
            stmt.setInt(2, clienteId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void excluirPorCliente(int idCliente) {
        String sql = "DELETE FROM contato_cliente WHERE cliente_id=?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
