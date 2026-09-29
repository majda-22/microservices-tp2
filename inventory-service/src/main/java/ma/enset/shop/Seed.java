package ma.enset.shop;
import org.springframework.context.annotation.*;import org.springframework.boot.CommandLineRunner;import java.math.BigDecimal;
@Configuration public class Seed {@Bean CommandLineRunner seedData(ProductRepository r){return args->{r.save(new Product(null,"Ordinateur portable",new BigDecimal("8900.00"),12));r.save(new Product(null,"Écran 27 pouces",new BigDecimal("2450.00"),25));r.save(new Product(null,"Clavier mécanique",new BigDecimal("650.00"),40));};}}
