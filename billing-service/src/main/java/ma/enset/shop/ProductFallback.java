package ma.enset.shop;
import org.springframework.stereotype.Component;import org.springframework.cloud.openfeign.FallbackFactory;
@Component public class ProductFallback implements FallbackFactory<ProductClient> {public ProductClient create(Throwable cause){return id->new ProductView(id,"Produit temporairement indisponible",null,0,true);}}
