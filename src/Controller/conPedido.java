package Controller;

import Model.Cliente;
import Model.Conexao;
import Model.ItemPedido;
import Model.Pedido;
import Model.StatusPagamento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Vector;
import javax.swing.JOptionPane;

public class conPedido {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private LocalDateTime paraHorarioLocal(Timestamp ts) {
        return ts.toLocalDateTime().atZone(ZoneOffset.UTC)
                .withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
    }

    private StatusPagamento textoParaStatus(String texto) {
        StatusPagamento[] todos = StatusPagamento.values();
        if (texto != null) {
            for (int i = 0; i < todos.length; i++) {
                if (todos[i].name().equalsIgnoreCase(texto.trim())) {
                    return todos[i];
                }
            }
        }
        return StatusPagamento.ABERTO;
    }

    public int Cadastrar(Pedido p) {
        String sql = "insert into dbo.Pedido (id_cliente, status) values (?, ?)";
        StatusPagamento status = p.getStatus() != null ? p.getStatus() : StatusPagamento.ABERTO;
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdCliente());
            ps.setString(2, status.name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int novoId = rs.getInt(1);
                    JOptionPane.showMessageDialog(null, "Pedido " + novoId + " criado! Agora adicione os itens.");
                    return novoId;
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 547) {
                JOptionPane.showMessageDialog(null, "Cliente não encontrado.");
            } else {
                JOptionPane.showMessageDialog(null, "Erro ao criar pedido: " + e.getMessage());
            }
        }
        return 0;
    }

    public Pedido BuscarId(int id) {
        String sql = "select * from dbo.Pedido where id_pedido = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pedido p = new Pedido();
                    p.setIdPedido(rs.getInt("id_pedido"));
                    p.setIdCliente(rs.getInt("id_cliente"));
                    Timestamp ts = rs.getTimestamp("data_pedido");
                    if (ts != null) {
                        p.setDataPedido(paraHorarioLocal(ts));
                    }
                    p.setStatus(textoParaStatus(rs.getString("status")));
                    p.setTotal(rs.getDouble("total"));
                    return p;
                }
                JOptionPane.showMessageDialog(null, "Pedido não encontrado.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar pedido: " + e.getMessage());
        }
        return null;
    }

    public void Alterar(Pedido p) {
        String sql = "update dbo.Pedido set id_cliente = ?, status = ? where id_pedido = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getIdCliente());
            ps.setString(2, p.getStatus().name());
            ps.setInt(3, p.getIdPedido());
            int linhas = ps.executeUpdate();
            if (linhas > 0) {
                JOptionPane.showMessageDialog(null, "Pedido alterado com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Nenhum pedido encontrado com esse ID.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 547) {
                JOptionPane.showMessageDialog(null, "Cliente não encontrado.");
            } else {
                JOptionPane.showMessageDialog(null, "Erro ao alterar pedido: " + e.getMessage());
            }
        }
    }

    public void Excluir(int id) {
        try (Connection con = Conexao.conectar()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement("delete from dbo.ItemPedido where id_pedido = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                int linhas;
                try (PreparedStatement ps = con.prepareStatement("delete from dbo.Pedido where id_pedido = ?")) {
                    ps.setInt(1, id);
                    linhas = ps.executeUpdate();
                }
                con.commit();
                if (linhas > 0) {
                    JOptionPane.showMessageDialog(null, "Pedido excluído com sucesso!");
                } else {
                    JOptionPane.showMessageDialog(null, "Nenhum pedido encontrado com esse ID.");
                }
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 547) {
                JOptionPane.showMessageDialog(null, "Não é possível excluir: este pedido já possui uma venda registrada.");
            } else {
                JOptionPane.showMessageDialog(null, "Erro ao excluir pedido: " + e.getMessage());
            }
        }
    }

    public Vector Listar() {
        Vector lista = new Vector();
        String sql = "select p.id_pedido, p.id_cliente, c.nome, p.data_pedido, p.status, p.total "
                + "from dbo.Pedido p join dbo.Cliente c on c.id_cliente = p.id_cliente "
                + "order by p.id_pedido desc";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vector linha = new Vector();
                linha.add(rs.getInt("id_pedido"));
                linha.add(rs.getInt("id_cliente"));
                linha.add(rs.getString("nome"));
                Timestamp ts = rs.getTimestamp("data_pedido");
                linha.add(ts != null ? paraHorarioLocal(ts).format(FORMATO) : "");
                linha.add(rs.getString("status"));
                linha.add(rs.getDouble("total"));
                lista.add(linha);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao listar pedidos: " + e.getMessage());
        }
        return lista;
    }

    public Cliente BuscarCliente(int idPedido) {
        String sql = "select c.id_cliente, c.nome from dbo.Pedido p "
                + "join dbo.Cliente c on c.id_cliente = p.id_cliente where p.id_pedido = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente c = new Cliente();
                    c.setId(rs.getInt("id_cliente"));
                    c.setNome(rs.getString("nome"));
                    return c;
                }
                JOptionPane.showMessageDialog(null, "Pedido não encontrado.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar cliente do pedido: " + e.getMessage());
        }
        return null;
    }

    public Vector ListarItens(int idPedido) {
        Vector lista = new Vector();
        String sql = "select i.id_produto, pr.item, i.quantidade, i.preco_unitario, i.subtotal "
                + "from dbo.ItemPedido i join dbo.Produto pr on pr.id_produto = i.id_produto "
                + "where i.id_pedido = ? order by pr.item";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Vector linha = new Vector();
                    linha.add(rs.getInt("id_produto"));
                    linha.add(rs.getString("item"));
                    linha.add(rs.getInt("quantidade"));
                    linha.add(rs.getDouble("preco_unitario"));
                    linha.add(rs.getDouble("subtotal"));
                    lista.add(linha);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao listar itens: " + e.getMessage());
        }
        return lista;
    }

    private boolean podeEditarItens(Connection con, int idPedido) throws SQLException {
        String status = null;
        try (PreparedStatement ps = con.prepareStatement("select status from dbo.Pedido where id_pedido = ?")) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    status = rs.getString("status");
                }
            }
        }
        if (status == null) {
            JOptionPane.showMessageDialog(null, "Pedido não encontrado.");
            return false;
        }
        if (!status.trim().equalsIgnoreCase("ABERTO")) {
            JOptionPane.showMessageDialog(null, "Só é possível alterar os itens de pedidos ABERTOS.");
            return false;
        }
        return true;
    }

    private void recalcularTotal(Connection con, int idPedido) throws SQLException {
        String sql = "update dbo.Pedido set total = "
                + "(select coalesce(sum(subtotal), 0) from dbo.ItemPedido where id_pedido = ?) "
                + "where id_pedido = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            ps.setInt(2, idPedido);
            ps.executeUpdate();
        }
    }

    public boolean AdicionarItem(ItemPedido item) {
        try (Connection con = Conexao.conectar()) {
            if (!podeEditarItens(con, item.getIdPedido())) {
                return false;
            }
            double preco = -1;
            int estoque = 0;
            try (PreparedStatement ps = con.prepareStatement("select preco, estoque from dbo.Produto where id_produto = ?")) {
                ps.setInt(1, item.getIdProduto());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        preco = rs.getDouble("preco");
                        estoque = rs.getInt("estoque");
                    }
                }
            }
            if (preco < 0) {
                JOptionPane.showMessageDialog(null, "Produto não encontrado.");
                return false;
            }

            int jaNoPedido = 0;
            try (PreparedStatement ps = con.prepareStatement("select quantidade from dbo.ItemPedido where id_pedido = ? and id_produto = ?")) {
                ps.setInt(1, item.getIdPedido());
                ps.setInt(2, item.getIdProduto());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        jaNoPedido = rs.getInt("quantidade");
                    }
                }
            }
            if (jaNoPedido + item.getQuantidade() > estoque) {
                JOptionPane.showMessageDialog(null, "Estoque insuficiente. Disponível: " + estoque
                        + " | Já no pedido: " + jaNoPedido);
                return false;
            }

            con.setAutoCommit(false);
            try {
                int linhas;
                String sqlSomar = "update dbo.ItemPedido set quantidade = quantidade + ? where id_pedido = ? and id_produto = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlSomar)) {
                    ps.setInt(1, item.getQuantidade());
                    ps.setInt(2, item.getIdPedido());
                    ps.setInt(3, item.getIdProduto());
                    linhas = ps.executeUpdate();
                }
                if (linhas == 0) {
                    String sqlNovo = "insert into dbo.ItemPedido (id_pedido, id_produto, quantidade, preco_unitario) values (?, ?, ?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(sqlNovo)) {
                        ps.setInt(1, item.getIdPedido());
                        ps.setInt(2, item.getIdProduto());
                        ps.setInt(3, item.getQuantidade());
                        ps.setDouble(4, preco);
                        ps.executeUpdate();
                    }
                }
                recalcularTotal(con, item.getIdPedido());
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao adicionar item: " + e.getMessage());
        }
        return false;
    }

    public boolean RemoverItem(int idPedido, int idProduto) {
        try (Connection con = Conexao.conectar()) {
            if (!podeEditarItens(con, idPedido)) {
                return false;
            }
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement("delete from dbo.ItemPedido where id_pedido = ? and id_produto = ?")) {
                    ps.setInt(1, idPedido);
                    ps.setInt(2, idProduto);
                    ps.executeUpdate();
                }
                recalcularTotal(con, idPedido);
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao remover item: " + e.getMessage());
        }
        return false;
    }
}