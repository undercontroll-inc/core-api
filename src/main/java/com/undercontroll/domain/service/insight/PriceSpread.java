package com.undercontroll.domain.service.insight;

import com.undercontroll.domain.model.market.MarketProductCurrent;

record PriceSpread(MarketProductCurrent product, double pct) {
}
