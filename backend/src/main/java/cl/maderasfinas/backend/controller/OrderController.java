package cl.maderasfinas.backend.controller;
import cl.maderasfinas.backend.dto.ApiDtos.*;
import cl.maderasfinas.backend.model.*;
import cl.maderasfinas.backend.service.OrderService;

import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import java.util.List;import java.util.Map;
import org.springframework.security.core.Authentication;import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1/orders") public class OrderController {
 private final OrderService service;public OrderController(OrderService s){service=s;}
 @GetMapping public List<OrderView> all(){return service.all().stream().map(this::view).toList();}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public OrderView create(@RequestBody OrderRequest r,Authentication auth){
  boolean cliente=auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_CLIENTE"));
  if(cliente&&(r.email()==null||!r.email().equalsIgnoreCase(auth.getName())))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Solo puedes crear pedidos para tu propia cuenta");
  return view(service.create(r));
 }
 @PatchMapping("/{id}/status") public OrderView status(@PathVariable Long id,@RequestBody Map<String,String> r){return view(service.status(id,r.get("estado")));}
 private OrderView view(PurchaseOrder o){return new OrderView("PED-"+o.getId(),o.getCliente(),o.getEmail(),o.getTelefono(),o.getArticulos().stream().map(i->new OrderItemView(i.getProducto().getCodigo(),i.getNombreProducto(),i.getPrecioUnitario(),i.getCantidad())).toList(),o.getTotal(),o.getEstado(),o.getCreadoEn());}
}
