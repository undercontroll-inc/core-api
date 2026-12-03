package com.undercontroll.application.usecase.demand;

import com.undercontroll.application.port.in.demand.DeleteDemandUseCase;
import com.undercontroll.domain.repository.DemandRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteDemandService implements DeleteDemandUseCase {

    private final DemandRepository demandGateway;

    @Override
    public void execute(Integer demandId) {
        demandGateway.deleteById(demandId);
        log.info("Demand deleted demandId={}", demandId);
    }
}
