package ma.enset.shop;
import org.springframework.web.bind.annotation.*; import org.springframework.cloud.context.config.annotation.RefreshScope; import org.springframework.beans.factory.annotation.Value; import java.util.Map;
@RestController @RefreshScope public class ConfigController {@Value("${shop.message}") String message; @GetMapping("/config-info") public Map<String,String> info(){return Map.of("message",message);}}
