package View;

import Controller.conCliente;
import Controller.conPedido;
import Controller.conProduto;
import Model.ItemPedido;
import Model.Pedido;
import Model.StatusPagamento;
import java.util.Vector;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class frmPedido extends javax.swing.JFrame {

    private conPedido controllerPedido;
    private conCliente controllerCliente;
    private conProduto controllerProduto;
    
    private class ClienteItem {
        private int id;
        private String nome;
        public ClienteItem(int id, String nome) { this.id = id; this.nome = nome; }
        public int getId() { return id; }
        @Override public String toString() { return id + " - " + nome; }
    }

    private class ProdutoItem {
        private int id;
        private String nome;
        private double preco;
        public ProdutoItem(int id, String nome, double preco) { this.id = id; this.nome = nome; this.preco = preco; }
        public int getId() { return id; }
        public double getPreco() { return preco; }
        @Override public String toString() { return id + " - " + nome + " (R$ " + String.format("%.2f", preco) + ")"; }
    }

    public frmPedido() {
        initComponents();
        setSize(815, 620);
        setLocationRelativeTo(null);
        
        controllerPedido = new conPedido();
        controllerCliente = new conCliente();
        controllerProduto = new conProduto();
        
        carregarClientes();
        carregarProdutos();
        carregarStatus();
        atualizarTabelaPedidos();
        limparFormulario();
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowActivated(java.awt.event.WindowEvent e) {
                atualizarTabelaPedidos();
            }
        });
    }

    private void carregarClientes() {
        cbCliente.removeAllItems();
        Vector lista = controllerCliente.Listar();
        if (lista != null) {
            for (Object obj : lista) {
                Vector linha = (Vector) obj;
                cbCliente.addItem(new ClienteItem((int) linha.get(0), (String) linha.get(1)));
            }
        }
    }

    
    private void carregarProdutos() {
        cbProduto.removeAllItems();

        Vector lista = controllerProduto.Listar();

        if (lista != null) {
            for (Object obj : lista) {
                Vector linha = (Vector) obj;

                cbProduto.addItem(new ProdutoItem(
                    (int) linha.get(0),
                    (String) linha.get(1),
                    ((Number) linha.get(3)).doubleValue()
                ));
            }
        }

        atualizarPrecoProduto();
    }


    private void carregarStatus() {
        cbStatus.setModel(new DefaultComboBoxModel<>(StatusPagamento.values()));
    }

    private void atualizarPrecoProduto() {
        ProdutoItem item = (ProdutoItem) cbProduto.getSelectedItem();
        if (item != null) {
            txtPrecoUnitario.setText(String.format("%.2f", item.getPreco()).replace(",", "."));
        }
    }

    private void atualizarTabelaPedidos() {
        DefaultTableModel model = (DefaultTableModel) tblPedidos.getModel();
        model.setRowCount(0);
        Vector lista = controllerPedido.Listar();
        if (lista != null) {
            for (Object obj : lista) {
                model.addRow((Vector) obj);
            }
        }
    }

    private void atualizarTabelaItens(int idPedido) {
        DefaultTableModel model = (DefaultTableModel) tblItens.getModel();
        model.setRowCount(0);
        Vector lista = controllerPedido.ListarItens(idPedido);
        if (lista != null) {
            for (Object obj : lista) {
                model.addRow((Vector) obj);
            }
        }
    }

    private void recarregarPedidoAtual(int idPedido) {
        Pedido p = controllerPedido.BuscarId(idPedido);
        if (p != null) {
            txtTotalPedido.setText(String.format("%.2f", p.getTotal()).replace(",", "."));
        }
    }

    private void limparFormulario() {
        txtIdPedido.setText("");
        txtTotalPedido.setText("0.00");
        spnQuantidade.setValue(1);
        ((DefaultTableModel) tblItens.getModel()).setRowCount(0);
        habilitarCamposItens(false);
    }

    private void habilitarCamposItens(boolean habilitado) {
        cbProduto.setEnabled(habilitado);
        spnQuantidade.setEnabled(habilitado);
        btnAdicionarItem.setEnabled(habilitado);
        btnRemoverItem.setEnabled(habilitado);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        txtIdPedido = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        cbCliente = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        cbStatus = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtTotalPedido = new javax.swing.JTextField();
        btnNovoPedido = new javax.swing.JButton();
        btnSalvarPedido = new javax.swing.JButton();
        btnExcluirPedido = new javax.swing.JButton();
        btnLimpar = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        cbProduto = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        spnQuantidade = new javax.swing.JSpinner();
        jLabel7 = new javax.swing.JLabel();
        txtPrecoUnitario = new javax.swing.JTextField();
        btnAdicionarItem = new javax.swing.JButton();
        btnRemoverItem = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPedidos = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblItens = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gerenciamento de Pedidos");
        setResizable(false);
        getContentPane().setLayout(null);

        jLabel1.setText("ID Pedido:");
        getContentPane().add(jLabel1);
        jLabel1.setBounds(20, 20, 70, 25);

        txtIdPedido.setEditable(false);
        getContentPane().add(txtIdPedido);
        txtIdPedido.setBounds(90, 20, 80, 25);

        jLabel2.setText("Cliente:");
        getContentPane().add(jLabel2);
        jLabel2.setBounds(190, 20, 50, 25);

        getContentPane().add(cbCliente);
        cbCliente.setBounds(240, 20, 200, 25);

        jLabel3.setText("Status:");
        getContentPane().add(jLabel3);
        jLabel3.setBounds(20, 60, 50, 25);

        getContentPane().add(cbStatus);
        cbStatus.setBounds(70, 60, 150, 25);

        jLabel4.setText("Total (R$):");
        getContentPane().add(jLabel4);
        jLabel4.setBounds(240, 60, 70, 25);

        txtTotalPedido.setEditable(false);
        getContentPane().add(txtTotalPedido);
        txtTotalPedido.setBounds(310, 60, 130, 25);

        btnNovoPedido.setText("Novo Pedido");
        btnNovoPedido.addActionListener(this::btnNovoPedidoActionPerformed);
        getContentPane().add(btnNovoPedido);
        btnNovoPedido.setBounds(20, 100, 130, 30);

        btnSalvarPedido.setText("Salvar Pedido");
        btnSalvarPedido.addActionListener(this::btnSalvarPedidoActionPerformed);
        getContentPane().add(btnSalvarPedido);
        btnSalvarPedido.setBounds(160, 100, 130, 30);

        btnExcluirPedido.setText("Excluir Pedido");
        btnExcluirPedido.addActionListener(this::btnExcluirPedidoActionPerformed);
        getContentPane().add(btnExcluirPedido);
        btnExcluirPedido.setBounds(300, 100, 130, 30);

        btnLimpar.setText("Limpar");
        btnLimpar.addActionListener(this::btnLimparActionPerformed);
        getContentPane().add(btnLimpar);
        btnLimpar.setBounds(440, 100, 100, 30);

        jLabel5.setText("Produto:");
        getContentPane().add(jLabel5);
        jLabel5.setBounds(20, 160, 60, 25);

        cbProduto.addActionListener(this::cbProdutoActionPerformed);
        getContentPane().add(cbProduto);
        cbProduto.setBounds(80, 160, 200, 25);

        jLabel6.setText("Qtd:");
        getContentPane().add(jLabel6);
        jLabel6.setBounds(290, 160, 30, 25);

        spnQuantidade.setModel(new javax.swing.SpinnerNumberModel(1, 1, null, 1));
        getContentPane().add(spnQuantidade);
        spnQuantidade.setBounds(320, 160, 60, 25);

        jLabel7.setText("Preço:");
        getContentPane().add(jLabel7);
        jLabel7.setBounds(390, 160, 40, 25);

        txtPrecoUnitario.setEditable(false);
        getContentPane().add(txtPrecoUnitario);
        txtPrecoUnitario.setBounds(430, 160, 80, 25);

        btnAdicionarItem.setText("Adicionar Item");
        btnAdicionarItem.addActionListener(this::btnAdicionarItemActionPerformed);
        getContentPane().add(btnAdicionarItem);
        btnAdicionarItem.setBounds(520, 160, 130, 25);

        btnRemoverItem.setText("Remover Item");
        btnRemoverItem.addActionListener(this::btnRemoverItemActionPerformed);
        getContentPane().add(btnRemoverItem);
        btnRemoverItem.setBounds(660, 160, 120, 25);

        tblPedidos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Pedido", "ID Cliente", "Cliente", "Data", "Status", "Total"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPedidos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPedidosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblPedidos);

        getContentPane().add(jScrollPane1);
        jScrollPane1.setBounds(20, 220, 760, 160);

        tblItens.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Prod", "Item", "Qtd", "Preço Unit", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblItens);

        getContentPane().add(jScrollPane2);
        jScrollPane2.setBounds(20, 400, 760, 160);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNovoPedidoActionPerformed(java.awt.event.ActionEvent evt) {
        ClienteItem cliente = (ClienteItem) cbCliente.getSelectedItem();
        if (cliente == null) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente.");
            return;
        }

        Pedido p = new Pedido();
        p.setIdCliente(cliente.getId());
        p.setStatus(StatusPagamento.ABERTO);

        int novoId = controllerPedido.Cadastrar(p);
        if (novoId > 0) {
            txtIdPedido.setText(String.valueOf(novoId));
            cbStatus.setSelectedItem(StatusPagamento.ABERTO);
            atualizarTabelaPedidos();
            atualizarTabelaItens(novoId);
            habilitarCamposItens(true);
        }
    }

    private void btnSalvarPedidoActionPerformed(java.awt.event.ActionEvent evt) {
        if (txtIdPedido.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido para alterar.");
            return;
        }

        ClienteItem cliente = (ClienteItem) cbCliente.getSelectedItem();
        StatusPagamento status = (StatusPagamento) cbStatus.getSelectedItem();

        Pedido p = new Pedido();
        p.setIdPedido(Integer.parseInt(txtIdPedido.getText()));
        p.setIdCliente(cliente.getId());
        p.setStatus(status);

        controllerPedido.Alterar(p);
        atualizarTabelaPedidos();
    }

    private void btnExcluirPedidoActionPerformed(java.awt.event.ActionEvent evt) {
        if (txtIdPedido.getText().isEmpty()) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, "Excluir o pedido e seus itens?", "Confirmação", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int idPedido = Integer.parseInt(txtIdPedido.getText());
            controllerPedido.Excluir(idPedido);
            limparFormulario();
            atualizarTabelaPedidos();
        }
    }

    private void btnLimparActionPerformed(java.awt.event.ActionEvent evt) {
        limparFormulario();
    }

    private void cbProdutoActionPerformed(java.awt.event.ActionEvent evt) {
        atualizarPrecoProduto();
    }

    private void btnAdicionarItemActionPerformed(java.awt.event.ActionEvent evt) {
        if (txtIdPedido.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Crie ou selecione um pedido primeiro!");
            return;
        }

        ProdutoItem produto = (ProdutoItem) cbProduto.getSelectedItem();
        if (produto == null) return;

        int idPedido = Integer.parseInt(txtIdPedido.getText());
        int qtd = (int) spnQuantidade.getValue();

        ItemPedido item = new ItemPedido();
        item.setIdPedido(idPedido);
        item.setIdProduto(produto.getId());
        item.setQuantidade(qtd);
        item.setPrecoUni(produto.getPreco());

        if (controllerPedido.AdicionarItem(item)) {
            atualizarTabelaItens(idPedido);
            recarregarPedidoAtual(idPedido);
            atualizarTabelaPedidos();
        }
    }

    private void btnRemoverItemActionPerformed(java.awt.event.ActionEvent evt) {
        int row = tblItens.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um item na tabela.");
            return;
        }

        int idPedido = Integer.parseInt(txtIdPedido.getText());
        int idProduto = Integer.parseInt(tblItens.getValueAt(row, 0).toString());

        if (controllerPedido.RemoverItem(idPedido, idProduto)) {
            atualizarTabelaItens(idPedido);
            recarregarPedidoAtual(idPedido);
            atualizarTabelaPedidos();
        }
    }

    private void tblPedidosMouseClicked(java.awt.event.MouseEvent evt) {
        int row = tblPedidos.getSelectedRow();
        if (row != -1) {
            int idPedido = Integer.parseInt(tblPedidos.getValueAt(row, 0).toString());
            int idCliente = Integer.parseInt(tblPedidos.getValueAt(row, 1).toString());
            Object statusObj = tblPedidos.getValueAt(row, 4);
            double total = ((Number) tblPedidos.getValueAt(row, 5)).doubleValue();

            txtIdPedido.setText(String.valueOf(idPedido));
            txtTotalPedido.setText(String.format("%.2f", total).replace(",", "."));

            for (int i = 0; i < cbCliente.getItemCount(); i++) {
                if (((ClienteItem) cbCliente.getItemAt(i)).getId() == idCliente) {
                    cbCliente.setSelectedIndex(i);
                    break;
                }
            }

            if (statusObj instanceof StatusPagamento) {
                cbStatus.setSelectedItem(statusObj);
            } else if (statusObj instanceof String) {
                cbStatus.setSelectedItem(StatusPagamento.valueOf((String) statusObj));
            }

            atualizarTabelaItens(idPedido);
            habilitarCamposItens(true);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdicionarItem;
    private javax.swing.JButton btnExcluirPedido;
    private javax.swing.JButton btnLimpar;
    private javax.swing.JButton btnNovoPedido;
    private javax.swing.JButton btnRemoverItem;
    private javax.swing.JButton btnSalvarPedido;
    private javax.swing.JComboBox<Object> cbCliente;
    private javax.swing.JComboBox<Object> cbProduto;
    private javax.swing.JComboBox<Object> cbStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSpinner spnQuantidade;
    private javax.swing.JTable tblItens;
    private javax.swing.JTable tblPedidos;
    private javax.swing.JTextField txtIdPedido;
    private javax.swing.JTextField txtPrecoUnitario;
    private javax.swing.JTextField txtTotalPedido;
    // End of variables declaration//GEN-END:variables
}
