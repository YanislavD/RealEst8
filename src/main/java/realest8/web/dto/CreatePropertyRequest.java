package realest8.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import realest8.property.model.Type;

import java.math.BigDecimal;

@Data
public class CreatePropertyRequest {

    @NotNull
    private String title;

    @NotNull
    private String description;

    @NotNull
    private BigDecimal price;

    @NotNull
    private String location;

    @NotBlank(message = "Снимката е задължителна")
    private String image;


    private double size;

    @NotNull
    private Type type;

    private Integer rooms;

    private Integer yearBuild;
}
