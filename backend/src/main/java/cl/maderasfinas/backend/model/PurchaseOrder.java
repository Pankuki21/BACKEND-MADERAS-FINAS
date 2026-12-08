package cl.maderasfinas.backend.model;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.Instant;import java.util.ArrayList;import java.util.List;
@Entity @Table(name="pedidos")
public class PurchaseOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=100) private String cliente;
 @Column(nullable=false,length=120) private String email;
 @Column(length=20) private String telefono;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal total=BigDecimal.ZERO;
 @Column(nullable=false,length=30) private String estado="Pendiente";
 @Column(nullable=false) private Instant creadoEn=Instant.now();
 @OneToMany(mappedBy="pedido",cascade=CascadeType.ALL,orphanRemoval=true) private List<OrderLine> articulos=new ArrayList<>();
 protected PurchaseOrder(){}
 public PurchaseOrder(String cliente,String email,String telefono){this.cliente=cliente;this.email=email;this.telefono=telefono;}
 public void addLine(OrderLine l){articulos.add(l);l.setPedido(this);total=total.add(l.getSubtotal());} public void setEstado(String e){estado=e;}
 public Long getId(){return id;} public String getCliente(){return cliente;} public String getEmail(){return email;} public String getTelefono(){return telefono;} public BigDecimal getTotal(){return total;} public String getEstado(){return estado;} public Instant getCreadoEn(){return creadoEn;} public List<OrderLine> getArticulos(){return articulos;}
}
