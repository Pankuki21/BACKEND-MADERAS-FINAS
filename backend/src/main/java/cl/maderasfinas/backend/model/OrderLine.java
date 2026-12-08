package cl.maderasfinas.backend.model;
import jakarta.persistence.*;import java.math.BigDecimal;
@Entity @Table(name="pedido_detalles")
public class OrderLine {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="pedido_id",nullable=false) private PurchaseOrder pedido;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="producto_id",nullable=false) private Product producto;
 @Column(nullable=false,length=100) private String nombreProducto;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal precioUnitario;
 @Column(nullable=false) private int cantidad;
 protected OrderLine(){}
 public OrderLine(Product p,int q){producto=p;nombreProducto=p.getNombre();precioUnitario=p.getPrecio();cantidad=q;}
 public void setPedido(PurchaseOrder p){pedido=p;} public BigDecimal getSubtotal(){return precioUnitario.multiply(BigDecimal.valueOf(cantidad));} public Product getProducto(){return producto;} public String getNombreProducto(){return nombreProducto;} public BigDecimal getPrecioUnitario(){return precioUnitario;} public int getCantidad(){return cantidad;}
}
