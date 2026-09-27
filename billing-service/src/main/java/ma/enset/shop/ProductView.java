package ma.enset.shop;
import java.math.BigDecimal;public record ProductView(Long id,String name,BigDecimal price,int quantity,boolean degraded){}
