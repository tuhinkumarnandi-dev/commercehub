package com.commercehub.shared.kernel.domain.valueobject;

import com.commercehub.shared.kernel.domain.exception.DomainException;

import java.util.Objects;

/**
 * Address Value Object.
 *
 * <p>Used across Order Service (delivery address), User Service (profile address),
 * and Shipping Service (pickup/delivery). Defined in shared-kernel so all
 * bounded contexts work with the same address concept.
 *
 * <p><b>Why a record?</b>
 * Address is a perfect record candidate: immutable, structural equality,
 * no behaviour beyond validation. Records give us all of this for free.
 *
 * <p><b>India-specific fields:</b>
 * PIN code instead of zip code, state names instead of state codes.
 * The platform's primary market is India — model the real world, not
 * a generic abstract address.
 *
 * <p><b>Snapshot semantics:</b>
 * When an Order captures a delivery address, it stores a snapshot of the
 * address at order time. Future changes to the user's address profile
 * do not retroactively change historical orders. This is why address is
 * a value object embedded in the Order rather than a foreign key to a
 * User address record.
 */
public record Address(
        String streetLine1,
        String streetLine2,   // Optional — apartment, floor etc.
        String city,
        String state,
        String country,
        String pinCode
) implements ValueObject {

    // Compact constructor — validation
    public Address {
        Objects.requireNonNull(streetLine1, "Street line 1 is required");
        Objects.requireNonNull(city, "City is required");
        Objects.requireNonNull(state, "State is required");
        Objects.requireNonNull(country, "Country is required");
        Objects.requireNonNull(pinCode, "PIN code is required");

        if (streetLine1.isBlank()) {
            throw new DomainException("Street address cannot be blank", "INVALID_ADDRESS");
        }
        if (city.isBlank()) {
            throw new DomainException("City cannot be blank", "INVALID_ADDRESS");
        }
        if (state.isBlank()) {
            throw new DomainException("State cannot be blank", "INVALID_ADDRESS");
        }
        if (!pinCode.matches("^[1-9][0-9]{5}$")) {
            throw new DomainException(
                    "Invalid Indian PIN code: " + pinCode, "INVALID_PIN_CODE");
        }

        // Normalize — trim whitespace from all fields
        streetLine1 = streetLine1.strip();
        streetLine2 = streetLine2 != null ? streetLine2.strip() : null;
        city = city.strip();
        state = state.strip();
        country = country.strip();
        pinCode = pinCode.strip();
    }

    // Factory method for most common case (India, no street line 2)
    public static Address of(String streetLine1, String city,
                             String state, String pinCode) {
        return new Address(streetLine1, null, city, state, "India", pinCode);
    }

    public static Address of(String streetLine1, String streetLine2,
                             String city, String state, String pinCode) {
        return new Address(streetLine1, streetLine2, city, state, "India", pinCode);
    }

    /**
     * Returns a formatted single-line address for display in notifications, receipts etc.
     */
    public String toSingleLine() {
        var sb = new StringBuilder(streetLine1);
        if (streetLine2 != null && !streetLine2.isBlank()) {
            sb.append(", ").append(streetLine2);
        }
        sb.append(", ").append(city)
                .append(", ").append(state)
                .append(" - ").append(pinCode)
                .append(", ").append(country);
        return sb.toString();
    }

    /**
     * Returns true if PIN code is in a given set of serviceable PIN codes.
     * Used by Shipping Service to check delivery availability.
     */
    public boolean isServiceableBy(java.util.Set<String> serviceablePinCodes) {
        Objects.requireNonNull(serviceablePinCodes);
        return serviceablePinCodes.contains(this.pinCode);
    }
}