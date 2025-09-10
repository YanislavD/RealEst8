package realest8.web.dto;

import lombok.Data;
import realest8.property.model.Type;

import java.math.BigDecimal;

@Data
public class UpdatePropertyRequest {
    private String title;
    private String description;
    private BigDecimal price;
    private String location;
    private double size;
    private Integer rooms;
    private Integer yearBuild;
    private Type type;

}
