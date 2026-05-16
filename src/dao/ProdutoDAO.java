package dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import conexao.Conexao;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.Artista;
import models.Categoria;
import models.Produto;

public class ProdutoDAO {

    public List<Produto> listar() {
        List<Produto> lista = new ArrayList<>();

        String sql = "SELECT p.*, c.tipo AS categoria_tipo, a.nome AS artista_nome "
                + "FROM produto p "
                + "JOIN categoria c ON p.categoria_id = c.id "
                + "JOIN artista a ON p.artista_id = a.id";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Produto produto = new Produto();

                produto.setId(rs.getInt("id"));
                produto.setNome(rs.getString("nome"));
                produto.setPreco(rs.getDouble("preco"));
                produto.setQuantidade(rs.getInt("quantidade"));
                produto.setCor(rs.getString("cor"));
                produto.setPeso(rs.getDouble("peso"));
                produto.setDescricao(rs.getString("descricao"));

                Categoria categoria = new Categoria();
                categoria.setId(rs.getInt("categoria_id"));
                categoria.setTipo(rs.getString("categoria_tipo"));
                produto.setCategoria(categoria);

                Artista artista = new Artista();
                artista.setId(rs.getInt("artista_id"));
                artista.setNome(rs.getString("artista_nome"));
                produto.setArtista(artista);

                lista.add(produto);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar produtos!");
        }
        return lista;
    }

    public List<Produto> listarProdutosPorVenda(int idVenda) {
        List<Produto> lista = new ArrayList<>();

        String sql = """
        SELECT p.id, p.nome, p.preco, iv.quantidade
        FROM item_venda iv
        JOIN produto p ON p.id = iv.produto_id
        WHERE iv.venda_id = ?
    """;

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idVenda);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Produto p = new Produto();
                p.setId(rs.getInt("id"));
                p.setNome(rs.getString("nome"));
                p.setPreco(rs.getDouble("preco"));
                p.setQuantidade(rs.getInt("quantidade"));

                lista.add(p);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar produtos da venda!");
        }
        return lista;
    }

    public List<Produto> getProduto(String nomeproduto) {

        String sql = """
        SELECT 
            p.*, 
            c.id AS categoria_id,
            c.tipo AS categoria_nome,
            a.id AS artista_id,
            a.nome AS artista_nome
        FROM produto p
        JOIN categoria c ON c.id = p.categoria_id
        JOIN artista a ON a.id = p.artista_id
        WHERE p.nome LIKE ?
    """;

        List<Produto> listaProdutos = new ArrayList<>();

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nomeproduto + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Produto produto = new Produto();

                produto.setId(rs.getInt("id"));
                produto.setNome(rs.getString("nome"));
                produto.setPreco(rs.getDouble("preco"));
                produto.setQuantidade(rs.getInt("quantidade"));
                produto.setCor(rs.getString("cor"));
                produto.setPeso(rs.getDouble("peso"));
                produto.setDescricao(rs.getString("descricao"));

                Categoria categoria = new Categoria();
                categoria.setId(rs.getInt("categoria_id"));
                categoria.setTipo(rs.getString("categoria_nome"));
                produto.setCategoria(categoria);

                Artista artista = new Artista();
                artista.setId(rs.getInt("artista_id"));
                artista.setNome(rs.getString("artista_nome"));
                produto.setArtista(artista);

                listaProdutos.add(produto);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar produtos!");
        }

        return listaProdutos;
    }

    public void atualizarEstoque(int idProduto, int quantidadeVendida) {

        String sql = "UPDATE produto SET quantidade = quantidade - ? WHERE id = ?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantidadeVendida);
            stmt.setInt(2, idProduto);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void excluir(int idProduto) {
        String sql = "DELETE FROM produto WHERE id = ?";

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idProduto);
            stmt.executeUpdate();

        } catch (SQLException e) {

            // MySQL: código de erro para violação de FK = 1451
            if (e.getErrorCode() == 1451) {
                throw new RuntimeException("Produto vinculado a outros registros", e);
            }

            throw new RuntimeException("Erro ao excluir produto", e);
        }
    }

    public Produto buscarPorId(int id) {

        String sql = """
        SELECT 
            p.*, 
            c.id AS categoria_id,
            c.tipo AS categoria_nome,
            a.id AS artista_id,
            a.nome AS artista_nome
        FROM produto p
        JOIN categoria c ON c.id = p.categoria_id
        JOIN artista a ON a.id = p.artista_id
        WHERE p.id = ?
    """;

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Produto p = new Produto();

                p.setId(rs.getInt("id"));
                p.setNome(rs.getString("nome"));
                p.setPreco(rs.getDouble("preco"));
                p.setQuantidade(rs.getInt("quantidade"));
                p.setCor(rs.getString("cor"));
                p.setPeso(rs.getDouble("peso"));
                p.setDescricao(rs.getString("descricao"));

                Categoria c = new Categoria();
                c.setId(rs.getInt("categoria_id"));
                c.setTipo(rs.getString("categoria_nome"));
                p.setCategoria(c);

                Artista a = new Artista();
                a.setId(rs.getInt("artista_id"));
                a.setNome(rs.getString("artista_nome"));
                p.setArtista(a);

                return p;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    public void inserir(Produto p) {
        String sql = """
        INSERT INTO produto 
        (nome, preco, quantidade, cor, peso, descricao, categoria_id, artista_id)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
    """;

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getNome());
            stmt.setDouble(2, p.getPreco());
            stmt.setInt(3, p.getQuantidade());
            stmt.setString(4, p.getCor());
            stmt.setDouble(5, p.getPeso());
            stmt.setString(6, p.getDescricao());
            stmt.setInt(7, p.getCategoria().getId());
            stmt.setInt(8, p.getArtista().getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void atualizar(Produto p) {
        String sql = """
        UPDATE produto SET
            nome = ?,
            preco = ?,
            quantidade = ?,
            cor = ?,
            peso = ?,
            descricao = ?,
            categoria_id = ?,
            artista_id = ?
        WHERE id = ?
    """;

        try (Connection conn = Conexao.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getNome());
            stmt.setDouble(2, p.getPreco());
            stmt.setInt(3, p.getQuantidade());
            stmt.setString(4, p.getCor());
            stmt.setDouble(5, p.getPeso());
            stmt.setString(6, p.getDescricao());
            stmt.setInt(7, p.getCategoria().getId());
            stmt.setInt(8, p.getArtista().getId());
            stmt.setInt(9, p.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
