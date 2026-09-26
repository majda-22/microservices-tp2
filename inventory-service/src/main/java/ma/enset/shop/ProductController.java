package ma.enset.shop;
import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus; import jakarta.validation.Valid; import java.util.List;
@RestController @RequestMapping("/products") public class ProductController {
 private final ProductRepository repository; public ProductController(ProductRepository r){repository=r;}
 @GetMapping public List<Product> all(){return repository.findAll();}
 @GetMapping("/{id}") public Product one(@PathVariable Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Product create(@Valid @RequestBody Product p){p.setId(null);return repository.save(p);}
 @PutMapping("/{id}") public Product update(@PathVariable Long id,@Valid @RequestBody Product p){one(id);p.setId(id);return repository.save(p);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){repository.delete(one(id));}
}
