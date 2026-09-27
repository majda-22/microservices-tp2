package ma.enset.shop;
import org.springframework.cloud.openfeign.FeignClient;import org.springframework.web.bind.annotation.*;
@FeignClient(name="inventory-service",fallbackFactory=ProductFallback.class) public interface ProductClient {@GetMapping("/products/{id}") ProductView get(@PathVariable("id") Long id);}
