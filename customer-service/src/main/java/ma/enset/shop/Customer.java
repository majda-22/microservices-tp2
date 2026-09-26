package ma.enset.shop;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import lombok.*;
@Entity @Data @NoArgsConstructor @AllArgsConstructor public class Customer { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @NotBlank private String name; @Email @NotBlank private String email; }
