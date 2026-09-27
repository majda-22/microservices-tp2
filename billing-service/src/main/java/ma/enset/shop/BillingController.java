package ma.enset.shop;
import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;import org.springframework.http.HttpStatus;import java.util.*;import java.math.BigDecimal;
@RestController @RequestMapping("/api/bills") public class BillingController {
 private final BillRepository repository;private final CustomerClient customers;private final ProductClient products;
 public BillingController(BillRepository r,CustomerClient c,ProductClient p){repository=r;customers=c;products=p;}
 @GetMapping public List<Bill> all(){return repository.findAll();}
 @GetMapping("/{id}") public Map<String,Object> one(@PathVariable Long id){Bill b=repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));CustomerView c=customers.get(b.getCustomerId());List<Map<String,Object>> items=b.getItems().stream().map(i->{ProductView p=products.get(i.getProductId());return Map.<String,Object>of("id",i.getId(),"product",p,"quantity",i.getQuantity(),"unitPrice",i.getUnitPrice(),"lineTotal",i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())));}).toList();BigDecimal total=b.getItems().stream().map(i->i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()))).reduce(BigDecimal.ZERO,BigDecimal::add);return Map.of("id",b.getId(),"billingDate",b.getBillingDate(),"customer",c,"items",items,"total",total,"degraded",c.degraded()||items.stream().anyMatch(i->((ProductView)i.get("product")).degraded()));}
}
