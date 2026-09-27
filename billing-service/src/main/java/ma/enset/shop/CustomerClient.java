package ma.enset.shop;
import org.springframework.cloud.openfeign.FeignClient;import org.springframework.web.bind.annotation.*;
@FeignClient(name="customer-service",fallbackFactory=CustomerFallback.class) public interface CustomerClient {@GetMapping("/customers/{id}") CustomerView get(@PathVariable("id") Long id);}
