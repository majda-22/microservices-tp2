package ma.enset.shop;
import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus; import jakarta.validation.Valid; import java.util.List;
@RestController @RequestMapping("/customers") public class CustomerController {
 private final CustomerRepository repository; public CustomerController(CustomerRepository r){repository=r;}
 @GetMapping public List<Customer> all(){return repository.findAll();}
 @GetMapping("/{id}") public Customer one(@PathVariable Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Customer create(@Valid @RequestBody Customer c){c.setId(null);return repository.save(c);}
 @PutMapping("/{id}") public Customer update(@PathVariable Long id,@Valid @RequestBody Customer c){one(id);c.setId(id);return repository.save(c);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){repository.delete(one(id));}
}
