package dao;

import java.sql.Statement;
import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.Cliente;
import models.Venda;

public class VendaDAO {

    public List<Venda> listar() {
        List<Venda> lista = new ArrayList<>();

        String sql = "SELECT v.*, c.nome AS cliente_nome "
                + "FROM venda v "
                + "JOIN cliente c ON v.cliente_id = c.id";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Venda venda = new Venda();

                venda.setId(rs.getInt("id"));
                venda.setPagamento(rs.getString("pagamento"));

                LocalDateTime data = rs.getTimestamp("data").toLocalDateTime();
                venda.setData(data);

                Cliente cliente = new Cliente();
                cliente.setId(rs.getInt("cliente_id"));
                cliente.setNome(rs.getString("cliente_nome"));

                venda.setCliente(cliente);

                lista.add(venda);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar vendas!");
        }

        return lista;
    }

    public int inserirVenda(Venda venda) {

        String sql = "INSERT INTO venda (pagamento, cliente_id) VALUES (?, ?)";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, venda.getPagamento());
            stmt.setInt(2, venda.getCliente().getId());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();

            if (rs.next()) {
                return rs.getInt(1); // ID da venda
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public void excluir(int idVenda) {
        String sql = "DELETE FROM venda WHERE id = ?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idVenda);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao excluir venda");
        }
    }
}
