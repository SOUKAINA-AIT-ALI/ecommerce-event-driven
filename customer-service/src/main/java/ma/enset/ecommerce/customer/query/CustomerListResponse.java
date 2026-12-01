package ma.enset.ecommerce.customer.query;

import java.util.List;

public record CustomerListResponse(List<CustomerResponse> customers) {
}
