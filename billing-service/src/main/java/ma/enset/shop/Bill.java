package ma.enset.shop;
import jakarta.persistence.*;import lombok.*;import java.time.LocalDate;import java.util.*;
@Entity @Data public class Bill {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; private LocalDate billingDate;private Long customerId;@OneToMany(mappedBy="bill",cascade=CascadeType.ALL,fetch=FetchType.EAGER) private List<ProductItem> items=new ArrayList<>();}
