package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.ContatoArtista;

public class ContatoArtistaDAO {
    public List<ContatoArtista> listarContatosPorArtista(int idArtista) {
        List<ContatoArtista> lista = new ArrayList<>();

        String sql = """
        SELECT ca.id, ca.numero
        FROM contato_artista ca
        JOIN artista a ON a.id = ca.artista_id
        WHERE ca.artista_id = ?
    """;

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idArtista);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ContatoArtista c = new ContatoArtista();
                c.setId(rs.getInt("id"));
                c.setNumero(rs.getString("numero"));

                lista.add(c);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar contatos do artista!");
        }
        return lista;
    }

    public void inserir(int artistaId, ContatoArtista c) {

        String sql = "INSERT INTO contato_artista (numero, artista_id) VALUES (?, ?)";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, c.getNumero());
            stmt.setInt(2, artistaId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void excluirPorArtista(int idArtista) {
        String sql = "DELETE FROM contato_artista WHERE artista_id=?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idArtista);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
