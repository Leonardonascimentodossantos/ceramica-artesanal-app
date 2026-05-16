package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import conexao.Conexao;
import models.Produto;

public class ItemVendaDAO {

    public void inserirItem(int vendaId, Produto p) {

        String sql = "INSERT INTO item_venda (quantidade, produto_id, venda_id) VALUES (?, ?, ?)";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, p.getQuantidade());
            stmt.setInt(2, p.getId());
            stmt.setInt(3, vendaId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
