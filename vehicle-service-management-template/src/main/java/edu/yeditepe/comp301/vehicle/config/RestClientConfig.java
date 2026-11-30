package edu.yeditepe.comp301.vehicle.config;
import org.springframework.context.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import java.net.http.HttpClient;
import java.time.Duration;
@Configuration
public class RestClientConfig {
    @Bean RestClient.Builder restClientBuilder() {
        var http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var factory=new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(5));
        return RestClient.builder().requestFactory(factory);
    }
}
