package edu.yeditepe.comp301.vehicle.client;
import edu.yeditepe.comp301.vehicle.error.ApiException;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.*;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.util.function.Supplier;
@Component
public class PartsInventoryClient {
    private final RestClient client;
    public PartsInventoryClient(RestClient.Builder b,@Value("${parts.inventory.base-url}") String url) {
        client=b.baseUrl(url).build();
    }
    public PartResponse getPart(Long id) {
        return call(() -> client.get().uri("/api/parts/{id}",id).retrieve().body(PartResponse.class),id);
    }
    public AvailabilityResponse checkAvailability(Long id,int quantity) {
        return call(() -> client.get().uri("/api/parts/{id}/availability?quantity={quantity}",id,quantity)
            .retrieve().body(AvailabilityResponse.class),id);
    }
    private <T> T call(Supplier<T> request,Long id) {
        try {
            T response=request.get();
            if(response==null) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,"Empty inventory response");
            return response;
        } catch(HttpClientErrorException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND,"Part not found: "+id);
        } catch(RestClientException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,"Parts Inventory Service unavailable");
        }
    }
    public record PartResponse(Long id,String partName,BigDecimal unitPrice,int availableQuantity) {}
    public record AvailabilityResponse(Long partId,int requestedQuantity,int availableQuantity,boolean available) {}
}
