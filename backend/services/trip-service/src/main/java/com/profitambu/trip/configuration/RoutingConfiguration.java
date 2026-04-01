package com.profitambu.trip.configuration;

import com.profitambu.trip.domain.RouteProvider;
import com.profitambu.trip.infrastructure.InternalRouteProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoutingConfiguration {

    @Bean
    @ConditionalOnMissingBean(RouteProvider.class)
    RouteProvider fallbackRouteProvider(InternalRouteProvider internalRouteProvider) {
        return internalRouteProvider;
    }
}
