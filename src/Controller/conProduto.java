package Controller;

import Model.Conexao;
import Model.Produto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import javax.swing.JOptionPane;

public class conProduto {

    private boolean nomeJaExiste(Connection con, String nome, int idIgnorado) throws SQLException {
        String sql = "select count(*) from dbo.Produto where item = ? and id_produto <> ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setInt(2, idIgnorado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
    

    public void Cadastrar(Produto p) {
        String sql = "insert into dbo.Produto (item, categoria, descricao, preco, estoque) values (?, ?, ?, ?, ?)";
        try (Connection con = Conexao.conectar()) {
            if (nomeJaExiste(con, p.getNome(), 0)) {
                JOptionPane.showMessageDialog(null, "Já existe um produto com o nome \"" + p.getNome() + "\".");
                return;
            }
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, p.getNome());
            ps.setString(2, p.getCategoria());
            ps.setString(3, p.getDescricao());
            ps.setDouble(4, p.getPreco());
            ps.setInt(5, p.getEstoque());
            ps.executeUpdate();
            ps.close();
            JOptionPane.showMessageDialog(null, "Produto cadastrado com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao cadastrar produto: " + e.getMessage());
        }
    }

    public Produto BuscarId(int id) {
        String sql = "select * from dbo.Produto where id_produto = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Produto p = new Produto();
                    p.setId(rs.getInt("id_produto"));
                    p.setNome(rs.getString("item"));
                    p.setCategoria(rs.getString("categoria"));
                    p.setDescricao(rs.getString("descricao"));
                    p.setPreco(rs.getDouble("preco"));
                    p.setEstoque(rs.getInt("estoque"));
                    return p;
                }
                JOptionPane.showMessageDialog(null, "Produto não encontrado.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar produto: " + e.getMessage());
        }
        return null;
    }

    public void Alterar(Produto p) {
        String sql = "update dbo.Produto set item = ?, categoria = ?, descricao = ?, preco = ?, estoque = ? where id_produto = ?";
        try (Connection con = Conexao.conectar()) {
            if (nomeJaExiste(con, p.getNome(), p.getId())) {
                JOptionPane.showMessageDialog(null, "Já existe outro produto com o nome \"" + p.getNome() + "\".");
                return;
            }
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, p.getNome());
            ps.setString(2, p.getCategoria());
            ps.setString(3, p.getDescricao());
            ps.setDouble(4, p.getPreco());
            ps.setInt(5, p.getEstoque());
            ps.setInt(6, p.getId());
            int linhas = ps.executeUpdate();
            ps.close();
            if (linhas > 0) {
                JOptionPane.showMessageDialog(null, "Produto alterado com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Nenhum produto encontrado com esse ID.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao alterar produto: " + e.getMessage());
        }
    }

    public void Excluir(int id) {
        String sql = "delete from dbo.Produto where id_produto = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int linhas = ps.executeUpdate();
            if (linhas > 0) {
                JOptionPane.showMessageDialog(null, "Produto excluído com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Nenhum produto encontrado com esse ID.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 547) {
                JOptionPane.showMessageDialog(null, "Não é possível excluir: este produto já foi usado em pedidos.");
            } else {
                JOptionPane.showMessageDialog(null, "Erro ao excluir produto: " + e.getMessage());
            }
        }
    }

    public Vector Listar() {
        Vector lista = new Vector();
        String sql = "select * from dbo.Produto order by id_produto";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vector linha = new Vector();
                linha.add(rs.getInt("id_produto"));
                linha.add(rs.getString("item"));
                linha.add(rs.getString("descricao"));
                linha.add(rs.getDouble("preco"));
                linha.add(rs.getInt("estoque"));
                linha.add(rs.getString("categoria"));
                lista.add(linha);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao listar produtos: " + e.getMessage());
        }
        return lista;
    }
}