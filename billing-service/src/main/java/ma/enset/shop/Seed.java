package ma.enset.shop;
import org.springframework.context.annotation.*;import org.springframework.boot.CommandLineRunner;import java.math.BigDecimal;import java.time.LocalDate;
@Configuration public class Seed {@Bean CommandLineRunner seedData(BillRepository r){return args->{Bill b=new Bill();b.setBillingDate(LocalDate.of(2026,9,27));b.setCustomerId(1L);for(long id=1;id<=2;id++){ProductItem item=new ProductItem();item.setProductId(id);item.setQuantity((int)id);item.setUnitPrice(new BigDecimal(id==1?"8900.00":"2450.00"));item.setBill(b);b.getItems().add(item);}r.save(b);};}}
