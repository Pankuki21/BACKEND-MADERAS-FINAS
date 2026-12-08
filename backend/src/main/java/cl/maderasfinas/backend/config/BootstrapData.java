package cl.maderasfinas.backend.config;
import cl.maderasfinas.backend.model.*;
import cl.maderasfinas.backend.repository.*;
import cl.maderasfinas.usuarios.controller.Role;
import cl.maderasfinas.usuarios.model.UserAccount;
import cl.maderasfinas.usuarios.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;import org.springframework.boot.CommandLineRunner;import org.springframework.context.annotation.Bean;import org.springframework.context.annotation.Configuration;import org.springframework.security.crypto.password.PasswordEncoder;import java.math.BigDecimal;import java.util.List;
@Configuration public class BootstrapData {
 @Bean CommandLineRunner init(ProductRepository products,UserRepository users,PasswordEncoder enc,@Value("${app.bootstrap.admin-email:}") String ae,@Value("${app.bootstrap.admin-password:}") String ap,@Value("${app.bootstrap.seller-email:}") String se,@Value("${app.bootstrap.seller-password:}") String sp){return args->{
 if(products.count()==0)products.saveAll(List.of(new Product("PR001","Mesa de comedor 6 puestos","Muebles","Madera de roble",8,new BigDecimal("250000"),25,5,"mesa-comedor.jpg"),new Product("PR002","Silla de comedor","Muebles","Madera de pino",3,new BigDecimal("65000"),120,10,"silla-comedor.jpg"),new Product("PR003","Escritorio ejecutivo","Oficina","Madera de nogal",10,new BigDecimal("380000"),15,3,"escritorio-ejecutivo.jpg"),new Product("PR004","Estantería de oficina","Oficina","Madera de pino",6,new BigDecimal("180000"),30,5,"estanteria-oficina.jpg"),new Product("PR005","Ropero con espejo","Muebles","Madera de roble",12,new BigDecimal("420000"),10,5,"ropero-espejo.jpg"),new Product("PR006","Mesón de cocina","Muebles","Madera de nogal",14,new BigDecimal("520000"),8,3,"encimera-cocina.jpg")));
 if(ae!=null&&!ae.isBlank()&&ap!=null&&!ap.isBlank()&&!users.existsByEmailIgnoreCase(ae))users.save(new UserAccount(null,"Administración","Maderas Finas",ae,enc.encode(ap),Role.ADMIN,null,null,null,null));
 if(se!=null&&!se.isBlank()&&sp!=null&&!sp.isBlank()&&!users.existsByEmailIgnoreCase(se))users.save(new UserAccount(null,"Vendedor","Maderas Finas",se,enc.encode(sp),Role.VENDEDOR,null,null,null,null));
 };}
}
