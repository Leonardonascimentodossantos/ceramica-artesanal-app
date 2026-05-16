package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.EnderecoArtista;

public class EnderecoArtistaDAO {
    public List<EnderecoArtista> listarEnderecosPorArtista(int idArtista) {
        List<EnderecoArtista> lista = new ArrayList<>();

        String sql = """
        SELECT e.id, e.cep, e.estado, e.cidade, e.rua, e.numero, e.complemento
        FROM endereco_artista e
        JOIN artista a ON a.id = e.artista_id
        WHERE e.artista_id = ?
    """;

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idArtista);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                EnderecoArtista e = new EnderecoArtista();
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
            JOptionPane.showMessageDialog(null, "Erro ao buscar endereços do artista!");
        }
        return lista;
    }

    public void inserir(int artistaId, EnderecoArtista e) {

        String sql = "INSERT INTO endereco_artista (cep, estado, cidade, rua, numero, complemento, artista_id) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, e.getCep());
            stmt.setString(2, e.getEstado());
            stmt.setString(3, e.getCidade());
            stmt.setString(4, e.getRua());
            stmt.setString(5, e.getNumero());
            stmt.setString(6, e.getComplemento());
            stmt.setInt(7, artistaId);

            stmt.executeUpdate();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public void excluirPorArtista(int idArtista) {
        String sql = "DELETE FROM endereco_artista WHERE artista_id=?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idArtista);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
