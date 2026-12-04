package com.undercontroll.application.controller.publicpage;

import com.undercontroll.application.dto.order.PublicShopDetails;
import com.undercontroll.domain.model.ShopProfile;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;

class PublicOrderControllerTestShop {
    @Bean
    PublicShopDetails publicShopDetails(ShopProfile shop) {
        return new PublicShopDetails(shop.name(), shop.zone());
    }

    @Bean
    ShopProfile shopProfile() {
        return new ShopProfile("Pelluci", "(11) 4000-1234", "5511999990000", "Rua A, 10", "Seg a sex, 9h às 18h",
                90, ZoneId.of("America/Sao_Paulo"), "https://loja.example");
    }
}
