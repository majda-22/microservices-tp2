package ma.enset.shop;
import org.springframework.stereotype.Component;import org.springframework.cloud.openfeign.FallbackFactory;
@Component public class CustomerFallback implements FallbackFactory<CustomerClient> {public CustomerClient create(Throwable cause){return id->new CustomerView(id,"Client temporairement indisponible","",true);}}
