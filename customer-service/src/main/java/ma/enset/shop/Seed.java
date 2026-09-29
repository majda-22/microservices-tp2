package ma.enset.shop;
import org.springframework.context.annotation.*; import org.springframework.boot.CommandLineRunner;
@Configuration public class Seed {@Bean CommandLineRunner seedData(CustomerRepository r){return args->{r.save(new Customer(null,"Majda Ait Lamouden","majda@example.test"));r.save(new Customer(null,"Salma Idrissi","salma@example.test"));r.save(new Customer(null,"Youssef Alami","youssef@example.test"));};}}
