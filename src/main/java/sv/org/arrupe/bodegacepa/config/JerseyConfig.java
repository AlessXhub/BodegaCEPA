package sv.org.arrupe.bodegacepa.config;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;
import sv.org.arrupe.bodegacepa.resource.ApiExceptionMapper;
import sv.org.arrupe.bodegacepa.resource.ProductoResource;

@Component
@ApplicationPath("/api")
public class JerseyConfig extends ResourceConfig {

    public JerseyConfig() {
        register(ProductoResource.class);
        register(ApiExceptionMapper.class);
    }
}
