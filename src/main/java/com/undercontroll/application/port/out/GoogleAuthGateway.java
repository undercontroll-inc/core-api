package com.undercontroll.application.port.out;



public interface GoogleAuthGateway {
    boolean verify(String idToken, String expectedEmail);
}
