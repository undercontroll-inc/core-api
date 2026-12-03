package com.undercontroll.application.port.in.order;



public interface LookupOrderByTokenUseCase {

    Integer execute(String token);
}
