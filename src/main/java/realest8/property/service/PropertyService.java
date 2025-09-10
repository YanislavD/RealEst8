package realest8.property.service;

import org.springframework.stereotype.Service;
import realest8.exception.DomainException;
import realest8.property.model.Property;
import realest8.property.model.Type;
import realest8.property.repository.PropertyRepository;
import realest8.user.model.User;
import realest8.user.repository.UserRepository;
import realest8.web.dto.CreatePropertyRequest;
import realest8.web.dto.UpdatePropertyRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    public PropertyService(PropertyRepository propertyRepository, UserRepository userRepository) {
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
    }

    public Property createProperty(CreatePropertyRequest request, UUID sellerId) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new DomainException("Seller not found"));

      Property property = initializeProperty(request, seller);

        return propertyRepository.save(property);
    }

    public Property getPropertyById(UUID propertyId) {
        return propertyRepository.findById(propertyId)
                .filter(Property::isActive)
                .orElseThrow(() -> new DomainException("Property not found"));
    }


    public Property getPropertyByIdAny(UUID propertyId) {
        return propertyRepository.findById(propertyId).orElse(null);
    }

    public List<Property> getAllOtherProperties(User currentUser) {
        return propertyRepository.findAllBySellerNot(currentUser);
    }

    public List<Property> getAllActivePropertiesExceptCurrentUser(User currentUser) {
        if (currentUser == null) {
            return propertyRepository.findAllByActiveTrue();
        }
        return propertyRepository.findAllByActiveTrueAndSellerIdNot(currentUser.getId());
    }

    public List<Property> getPropertiesBySeller(UUID sellerId) {
        return propertyRepository.findAllBySellerIdAndActiveTrue(sellerId);
    }

    public List<Property> getAllByType(Type type) {
        return propertyRepository.findByType(type);
    }

    public void deleteProperty(UUID propertyId, UUID sellerId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new DomainException("Property not found"));

        if (!property.getSeller().getId().equals(sellerId)) {
            throw new DomainException("You are not the owner of this property");
        }

        property.setActive(false);
        property.setUpdatedOn(LocalDateTime.now());

        propertyRepository.delete(property);
    }

    public Property updateProperty(UUID propertyId, UpdatePropertyRequest request, UUID sellerId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new DomainException("Property not found"));

        if (!property.getSeller().getId().equals(sellerId)) {
            throw new DomainException("You are not the owner of this property");
        }


        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setPrice(request.getPrice());
        property.setLocation(request.getLocation());
        property.setSize(request.getSize());
        property.setRooms(request.getRooms());
        property.setYearBuild(request.getYearBuild());
        property.setType(request.getType());
        property.setUpdatedOn(LocalDateTime.now());

        return propertyRepository.save(property);
    }

    private Property initializeProperty(CreatePropertyRequest request, User seller) {
        return Property.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .location(request.getLocation())
                .type(request.getType())
                .rooms(request.getRooms())
                .size(request.getSize())
                .yearBuild(request.getYearBuild())
                .image(request.getImage())
                .seller(seller)
                .active(true)
                .createdOn(LocalDateTime.now())
                .updatedOn(LocalDateTime.now())
                .build();
    }

    public List<Property> getActivePropertiesForSale(User user) {
        return propertyRepository.findAllBySellerAndActiveTrue(user);
    }

    public List<Property> getAllPropertiesForUser(User user) {
        List<Property> allProperties = new ArrayList<>();

        allProperties.addAll(propertyRepository.findAllBySeller(user));


        allProperties.addAll(propertyRepository.findAllByBuyer(user));

        return allProperties;
    }

    public List<Property> getFeaturedActiveProperties(int limit) {
        return propertyRepository.findAllByActiveTrue().stream()
                .sorted(Comparator.comparing(Property::getUpdatedOn, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<Property> filterActiveForBuy(User currentUser, BigDecimal budgetMax) {
        return propertyRepository.findAllByActiveTrue().stream()
                .filter(p -> currentUser == null || !p.getSeller().getId().equals(currentUser.getId()))
                .filter(p -> budgetMax == null || p.getPrice() == null || p.getPrice().compareTo(budgetMax) <= 0)
                .sorted(Comparator.comparing(Property::getUpdatedOn, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collect(Collectors.toList());
    }

    public long countActiveProperties() {
        return propertyRepository.countByActiveTrue();
    }
}
