package dao;

import conexao.Conexao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.Material;

public class MaterialDAO {

    public List<Material> listar() {
        List<Material> lista = new ArrayList<>();

        String sql = "SELECT * FROM material";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Material material = new Material();

                material.setId(rs.getInt("id"));
                material.setNome(rs.getString("nome"));
                material.setQuantidade(rs.getDouble("quantidade"));
                material.setDescricao(rs.getString("descricao"));

                lista.add(material);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar materiais!");
        }

        return lista;
    }

    public int cadastrar(Material m) {
        String sql = "INSERT INTO material (nome, quantidade, descricao) VALUES (?, ?, ?)";

        try (Connection con = Conexao.conectar(); PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, m.getNome());
            stmt.setDouble(2, m.getQuantidade());
            stmt.setString(3, m.getDescricao());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar material: " + e.getMessage());
        }

        return -1;
    }

    public void vincularFornecedor(int materialId, int fornecedorId) {
        String sql = "INSERT INTO fornecedor_material (fornecedor_id, material_id) VALUES (?, ?)";

        try (Connection con = Conexao.conectar(); PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, fornecedorId);
            stmt.setInt(2, materialId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao vincular fornecedor: " + e.getMessage());
        }
    }

    public Material buscarPorId(int id) {
        String sql = "SELECT * FROM material WHERE id = ?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Material m = new Material();
                m.setId(rs.getInt("id"));
                m.setNome(rs.getString("nome"));
                m.setQuantidade(rs.getDouble("quantidade"));
                m.setDescricao(rs.getString("descricao"));
                return m;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    public int buscarFornecedorDoMaterial(int materialId) {
        String sql = "SELECT fornecedor_id FROM fornecedor_material WHERE material_id = ?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, materialId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("fornecedor_id");
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return -1;
    }

    public void atualizar(Material m) {
        String sql = "UPDATE material SET nome=?, quantidade=?, descricao=? WHERE id=?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, m.getNome());
            stmt.setDouble(2, m.getQuantidade());
            stmt.setString(3, m.getDescricao());
            stmt.setInt(4, m.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM material WHERE id = ?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir material: " + e.getMessage());
        }
    }
}
