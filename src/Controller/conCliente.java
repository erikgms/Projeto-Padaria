package Controller;

import Model.Cliente;
import Model.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Vector;
import javax.swing.JOptionPane;

public class conCliente {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private LocalDateTime paraHorarioLocal(Timestamp ts) {
        return ts.toLocalDateTime().atZone(ZoneOffset.UTC)
                .withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
    }

    public void Cadastrar(Cliente c) {
        String sql = "insert into dbo.Cliente (nome, telefone) values (?, ?)";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setString(2, c.getTelefone());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Cliente cadastrado com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao cadastrar cliente: " + e.getMessage());
        }
    }

    public Cliente BuscarId(int id) {
        String sql = "select * from dbo.Cliente where id_cliente = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente c = new Cliente();
                    c.setId(rs.getInt("id_cliente"));
                    c.setNome(rs.getString("nome"));
                    c.setTelefone(rs.getString("telefone").trim());
                    Timestamp ts = rs.getTimestamp("data_registro");
                    if (ts != null) {
                        c.setDataRegistro(paraHorarioLocal(ts));
                    }
                    return c;
                }
                JOptionPane.showMessageDialog(null, "Cliente não encontrado.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar cliente: " + e.getMessage());
        }
        return null;
    }


    public void Alterar(Cliente c) {
        String sql = "update dbo.Cliente set nome = ?, telefone = ? where id_cliente = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setString(2, c.getTelefone());
            ps.setInt(3, c.getId());
            int linhas = ps.executeUpdate();
            if (linhas > 0) {
                JOptionPane.showMessageDialog(null, "Cliente alterado com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Nenhum cliente encontrado com esse ID.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao alterar cliente: " + e.getMessage());
        }
    }

    public void Excluir(int id) {
        String sql = "delete from dbo.Cliente where id_cliente = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int linhas = ps.executeUpdate();
            if (linhas > 0) {
                JOptionPane.showMessageDialog(null, "Cliente excluído com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Nenhum cliente encontrado com esse ID.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 547) { // violação de chave estrangeira
                JOptionPane.showMessageDialog(null, "Não é possível excluir: este cliente possui pedidos.");
            } else {
                JOptionPane.showMessageDialog(null, "Erro ao excluir cliente: " + e.getMessage());
            }
        }
    }

    public Vector Listar() {
        Vector lista = new Vector();
        String sql = "select * from dbo.Cliente order by id_cliente";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vector linha = new Vector();
                linha.add(rs.getInt("id_cliente"));
                linha.add(rs.getString("nome"));
                linha.add(rs.getString("telefone").trim());
                Timestamp ts = rs.getTimestamp("data_registro");
                linha.add(ts != null ? paraHorarioLocal(ts).format(FORMATO) : "");
                lista.add(linha);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao listar clientes: " + e.getMessage());
        }
        return lista;
    }
}