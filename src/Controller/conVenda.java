package Controller;

import Model.Conexao;
import Model.MetodoPagamento;
import Model.Venda;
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

public class conVenda {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static String metodoParaTexto(MetodoPagamento m) {
        if (m == null) {
            return null;
        }
        switch (m) {
            case DINHEIRO:
                return "Dinheiro";
            case CARTAO_CREDITO:
                return "Cartão Crédito";
            case CARTAO_DEBITO:
                return "Cartão Débito";
            case PIX:
                return "PIX";
            case VALE_ALIMENTACAO:
                return "Vale Alimentação";
            default:
                return m.name();
        }
    }

    public static MetodoPagamento textoParaMetodo(String texto) {
        if (texto == null) {
            return null;
        }
        texto = texto.trim();
        if (texto.equalsIgnoreCase("Dinheiro")) {
            return MetodoPagamento.DINHEIRO;
        } else if (texto.equalsIgnoreCase("Cartão Crédito")) {
            return MetodoPagamento.CARTAO_CREDITO;
        } else if (texto.equalsIgnoreCase("Cartão Débito")) {
            return MetodoPagamento.CARTAO_DEBITO;
        } else if (texto.equalsIgnoreCase("PIX")) {
            return MetodoPagamento.PIX;
        } else if (texto.equalsIgnoreCase("Vale Alimentação")) {
            return MetodoPagamento.VALE_ALIMENTACAO;
        }
        return null;
    }

    private LocalDateTime paraHorarioLocal(Timestamp ts) {
        return ts.toLocalDateTime().atZone(ZoneOffset.UTC)
                .withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
    }
    
    public void Cadastrar(Venda v) {
        if (v.getMetodoPagamento() == null) {
            JOptionPane.showMessageDialog(null, "Selecione o método de pagamento.");
            return;
        }
        String sql = "insert into dbo.Venda (id_pedido, total_pago, mtd_pag) values (?, ?, ?)";
        try (Connection con = Conexao.conectar()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, v.getIdPedido());
                    ps.setDouble(2, v.getTotalPago());
                    ps.setString(3, metodoParaTexto(v.getMetodoPagamento()));
                    ps.executeUpdate();
                }

                Vector<Object[]> itens = new Vector<>();
                String sqlItens = "select i.id_produto, i.quantidade, p.item "
                        + "from dbo.ItemPedido i join dbo.Produto p on p.id_produto = i.id_produto "
                        + "where i.id_pedido = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlItens)) {
                    ps.setInt(1, v.getIdPedido());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            itens.add(new Object[]{rs.getInt("id_produto"), rs.getInt("quantidade"), rs.getString("item")});
                        }
                    }
                }

                String sqlBaixa = "update dbo.Produto set estoque = estoque - ? where id_produto = ? and estoque >= ?";
                try (PreparedStatement ps = con.prepareStatement(sqlBaixa)) {
                    for (Object[] it : itens) {
                        ps.setInt(1, (int) it[1]);
                        ps.setInt(2, (int) it[0]);
                        ps.setInt(3, (int) it[1]);
                        if (ps.executeUpdate() == 0) {
                            con.rollback();
                            JOptionPane.showMessageDialog(null, "Estoque insuficiente para: " + it[2]);
                            return;
                        }
                    }
                }

                con.commit();
                JOptionPane.showMessageDialog(null, "Venda registrada com sucesso!");
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 2627) {
                JOptionPane.showMessageDialog(null, "Este pedido já possui uma venda registrada.");
            } else {
                JOptionPane.showMessageDialog(null, "Erro ao registrar venda: " + e.getMessage());
            }
        }
    }

    public Venda BuscarId(int id) {
        String sql = "select * from dbo.Venda where id_venda = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Venda v = new Venda();
                    v.setIdVenda(rs.getInt("id_venda"));
                    v.setIdPedido(rs.getInt("id_pedido"));
                    Timestamp ts = rs.getTimestamp("data_venda");
                    if (ts != null) {
                        v.setDataVenda(paraHorarioLocal(ts));
                    }
                    v.setTotalPago(rs.getDouble("total_pago"));
                    v.setMetodoPagamento(textoParaMetodo(rs.getString("mtd_pag")));
                    return v;
                }
                JOptionPane.showMessageDialog(null, "Venda não encontrada.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar venda: " + e.getMessage());
        }
        return null;
    }

    public void Alterar(Venda v) {
        if (v.getMetodoPagamento() == null) {
            JOptionPane.showMessageDialog(null, "Selecione o método de pagamento.");
            return;
        }
        String sql = "update dbo.Venda set id_pedido = ?, total_pago = ?, mtd_pag = ? where id_venda = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, v.getIdPedido());
            ps.setDouble(2, v.getTotalPago());
            ps.setString(3, metodoParaTexto(v.getMetodoPagamento()));
            ps.setInt(4, v.getIdVenda());
            int linhas = ps.executeUpdate();
            if (linhas > 0) {
                JOptionPane.showMessageDialog(null, "Venda alterada com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Nenhuma venda encontrada com esse ID.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 2627) {
                JOptionPane.showMessageDialog(null, "Esse pedido já possui outra venda registrada.");
            } else {
                JOptionPane.showMessageDialog(null, "Erro ao alterar venda: " + e.getMessage());
            }
        }
    }

    public void Excluir(int id) {
        String sql = "delete from dbo.Venda where id_venda = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int linhas = ps.executeUpdate();
            if (linhas > 0) {
                JOptionPane.showMessageDialog(null, "Venda excluída com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Nenhuma venda encontrada com esse ID.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao excluir venda: " + e.getMessage());
        }
    }

    public Vector Listar() {
        Vector lista = new Vector();
        String sql = "select * from dbo.Venda order by data_venda desc";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vector linha = new Vector();
                linha.add(rs.getInt("id_venda"));
                linha.add(rs.getInt("id_pedido"));
                Timestamp ts = rs.getTimestamp("data_venda");
                linha.add(ts != null ? paraHorarioLocal(ts).format(FORMATO) : "");
                linha.add(rs.getDouble("total_pago"));
                linha.add(rs.getString("mtd_pag"));
                lista.add(linha);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao listar vendas: " + e.getMessage());
        }
        return lista;
    }
}