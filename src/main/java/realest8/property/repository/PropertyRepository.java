package realest8.property.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import realest8.property.model.Property;
import realest8.property.model.Type;
import realest8.user.model.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface PropertyRepository  extends JpaRepository<Property, UUID> {

    List<Property> findByLocationContainingIgnoreCase(String location);
    List<Property> findByPriceBetween(BigDecimal min, BigDecimal max);


    List<Property> findAllByActiveTrue();

    List<Property> findAllByActiveTrueAndSellerNot(User seller);

    List<Property> findAllByActiveTrueAndSellerIdNot(UUID sellerId);

    List<Property> findAllBySellerIdAndActiveTrue(UUID sellerId);

    List<Property> findByType(Type type);

    List<Property> findAllBySellerNot(User seller);

    List<Property> seller(User seller);

    List<Property> findAllBySellerOrBuyer(User seller, User buyer);

    List<Property> findAllBySeller(User seller);

    List<Property> findAllByBuyer(User buyer);

    List<Property> findAllBySellerAndActiveTrue(User user);

    long countByActiveTrue();
}
