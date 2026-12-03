package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.chat.ShopSnapshot;

public interface ShopSnapshotLoader {

    ShopSnapshot load();
}
