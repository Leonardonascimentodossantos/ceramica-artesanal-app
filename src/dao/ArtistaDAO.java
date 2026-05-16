package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.Artista;

public class ArtistaDAO {

    public List<Artista> getArtista(String nomeArtista) {

        String sql = "SELECT * FROM artista WHERE nome LIKE ?";

        List<Artista> listaArtistas = new ArrayList<>();

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nomeArtista + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Artista artista = new Artista();

                artista.setId(rs.getInt("id"));
                artista.setNome(rs.getString("nome"));

                listaArtistas.add(artista);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar fornecedores!");
        }

        return listaArtistas;
    }

    public Artista buscarPorId(int id) {

        String sql = "SELECT * FROM artista WHERE id = ?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Artista artista = new Artista();

                artista.setId(rs.getInt("id"));
                artista.setNome(rs.getString("nome"));
                artista.setEmail(rs.getString("email"));

                return artista;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean atualizar(Artista a) {
        String sql = "UPDATE artista SET nome=?, email=? WHERE id=?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, a.getNome());
            stmt.setString(2, a.getEmail());
            stmt.setInt(3, a.getId());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int inserir(Artista artista) {

        String sql = "INSERT INTO artista (nome, email) VALUES (?, ?)";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, artista.getNome());
            stmt.setString(2, artista.getEmail());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();

            if (rs.next()) {
                return rs.getInt(1); // ID do artista
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public List<Artista> listar() {
        List<Artista> lista = new ArrayList<>();

        String sql = "SELECT * FROM artista";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Artista artista = new Artista();

                artista.setId(rs.getInt("id"));
                artista.setNome(rs.getString("nome"));
                artista.setEmail(rs.getString("email"));

                lista.add(artista);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar clientes!");
        }
        return lista;
    }

    public void excluir(int idArtista) {
        String sql = "DELETE FROM artista WHERE id = ?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idArtista);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao excluir artista");
        }
    }

    public boolean artistaTemProdutos(int artistaId) {
        String sql = "SELECT COUNT(*) FROM produto WHERE artista_id = ?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, artistaId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return false;
    }
}
