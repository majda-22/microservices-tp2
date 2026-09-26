package ma.enset.shop;
import jakarta.persistence.*;import lombok.*;import java.math.BigDecimal;import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity @Data public class ProductItem {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;private Long productId;private int quantity;private BigDecimal unitPrice;@ManyToOne @JsonIgnore private Bill bill;}
