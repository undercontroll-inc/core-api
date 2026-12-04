package com.undercontroll.application.controller;

import com.undercontroll.presentation.rest.controller.DemandController;
import com.undercontroll.application.dto.demand.CreateDemandCommand;
import com.undercontroll.application.dto.demand.DemandOutput;
import com.undercontroll.presentation.rest.mapper.DemandDtoMapperImpl;
import com.undercontroll.application.port.in.demand.CreateDemandUseCase;
import com.undercontroll.application.port.in.demand.DeleteAllDemandsByOrderUseCase;
import com.undercontroll.application.port.in.demand.DeleteDemandUseCase;
import com.undercontroll.application.port.in.demand.GetDemandsUseCase;
import com.undercontroll.application.port.out.TokenGateway;
import com.undercontroll.infrastructure.config.SecurityConfig;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DemandController.class)
@Import({SecurityConfig.class, DemandDtoMapperImpl.class})
class DemandControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateDemandUseCase createDemandPort;
    @MockitoBean
    private GetDemandsUseCase getDemandsPort;
    @MockitoBean
    private DeleteDemandUseCase deleteDemandPort;
    @MockitoBean
    private DeleteAllDemandsByOrderUseCase deleteAllDemandsByOrderPort;
    @MockitoBean
    private TokenGateway tokenGateway;

    @Test
    @WithMockUser(roles = "ADMINISTRATOR")
    @DisplayName("creates a demand from the request body")
    void createDemand() throws Exception {
        when(createDemandPort.execute(5, new CreateDemandCommand(10, 3L))).thenReturn(new DemandOutput(25, 10, 5, 3L));

        mockMvc.perform(post("/v1/api/orders/5/demands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"componentPartId\":10,\"quantity\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(25))
                .andExpect(jsonPath("$.componentId").value(10))
                .andExpect(jsonPath("$.quantity").value(3));
    }

    @Test
    @WithMockUser(roles = "ADMINISTRATOR")
    @DisplayName("lists and deletes demands of an order")
    void listAndDelete() throws Exception {
        when(getDemandsPort.execute(5, null)).thenReturn(List.of(new DemandOutput(25, 10, 5, 3L)));

        mockMvc.perform(get("/v1/api/orders/5/demands"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value(5));
        mockMvc.perform(delete("/v1/api/orders/5/demands/25")).andExpect(status().isNoContent());
        mockMvc.perform(delete("/v1/api/orders/5/demands")).andExpect(status().isNoContent());

        verify(deleteDemandPort).execute(25);
        verify(deleteAllDemandsByOrderPort).execute(5);
    }
}
