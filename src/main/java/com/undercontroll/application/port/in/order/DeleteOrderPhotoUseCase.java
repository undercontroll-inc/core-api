package com.undercontroll.application.port.in.order;



public interface DeleteOrderPhotoUseCase {

    void execute(Integer orderId, Long photoId);
}
