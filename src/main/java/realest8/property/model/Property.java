package realest8.property.model;

import jakarta.persistence.*;
import lombok.*;
import realest8.user.model.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;


@Builder
@Entity
@Data
@Table(name = "properties")
@NoArgsConstructor
@AllArgsConstructor
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private String image;

    @Column(nullable = false)
    private String location;

    private double size;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    private Integer rooms;

    private Integer yearBuild;

    @ManyToOne
    @JoinColumn(name = "seller_id", nullable = false, columnDefinition = "BINARY(16)")
    private User seller;

    @ManyToOne
    @JoinColumn(name = "buyer_id", columnDefinition = "BINARY(16)")
    private User buyer;

    private boolean active;

    @Column(nullable = false)
    private LocalDateTime createdOn;

    @Column(nullable = false)
    private LocalDateTime updatedOn;



}
