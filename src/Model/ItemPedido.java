package Model;
public class ItemPedido {
    private int idPedido;
    private int idProduto;
    private int quantidade;
    private double PrecoUni; 

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(int idProduto) {
        this.idProduto = idProduto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public double getPrecoUni() {
        return PrecoUni;
    }

    public void setPrecoUni(double PrecoUni) {
        this.PrecoUni = PrecoUni;
    }
    
}
