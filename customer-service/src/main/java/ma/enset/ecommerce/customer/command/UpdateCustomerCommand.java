package ma.enset.ecommerce.customer.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public final class UpdateCustomerCommand {
    @TargetAggregateIdentifier
    private final UUID customerId;
    private final String name;
    private final String address;
    private final String email;
    private final String phone;

    public UpdateCustomerCommand(UUID customerId, String name, String address, String email, String phone) {
        this.customerId = customerId;
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}
