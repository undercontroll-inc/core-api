package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.port.out.ShopSnapshotLoader;
import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.application.port.out.AnaSuggestionStore;
import com.undercontroll.domain.repository.AnnouncementRepository;
import com.undercontroll.domain.repository.ComponentPartRepository;
import com.undercontroll.application.port.out.CurrentUserIdPort;
import com.undercontroll.domain.repository.DemandRepository;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.model.Demand;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderItem;
import com.undercontroll.domain.model.User;
import com.undercontroll.domain.model.chat.ShopSnapshot;
import com.undercontroll.domain.model.chat.ShopSnapshotFactory;
import com.undercontroll.domain.model.chat.GroundedQuestionGenerator;
import com.undercontroll.infrastructure.gateway.ShopSnapshotLoaderImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetChatSuggestionsImplTest {

    @Mock
    private AnaSuggestionStore anaSuggestionStore;

    @Mock
    private OrderRepository orderGateway;

    @Mock
    private ComponentPartRepository componentGateway;

    @Mock
    private DemandRepository demandGateway;

    @Mock
    private AnnouncementRepository announcementGateway;

    @Mock
    private CurrentUserIdPort currentUserIdPort;

    private GetChatSuggestionsService useCase;

    @BeforeEach
    void setUp() {
        ShopSnapshotLoader loader = new ShopSnapshotLoaderImpl(
                orderGateway,
                componentGateway,
                demandGateway,
                announcementGateway
        );
        useCase = new GetChatSuggestionsService(
                anaSuggestionStore,
                loader,
                currentUserIdPort,
                4
        );
        when(currentUserIdPort.require()).thenReturn(3);
    }

    @Test
    @DisplayName("returns cached suggestions without hitting the database")
    void cacheHit() {
        when(anaSuggestionStore.findByUserId(3)).thenReturn(Optional.of(List.of("Pergunta cache")));

        List<String> response = useCase.execute(false);

        assertEquals(List.of("Pergunta cache"), response);
        verify(orderGateway, never()).findOpenRepairs(anyInt());
    }

    @Test
    @DisplayName("builds grounded suggestions from limited shop queries without an LLM")
    void cacheMissUsesShopFacts() {
        stubShop();
        when(anaSuggestionStore.findByUserId(3)).thenReturn(Optional.empty());

        List<String> response = useCase.execute(false);

        assertEquals(4, response.size());
        String joined = String.join(" ", response);
        assertTrue(joined.contains("Maria"));
        assertTrue(joined.contains("Resistência"));
        assertTrue(joined.contains("Capacitor"));
        assertTrue(joined.contains("Feriado"));
        verify(orderGateway, never()).findAll();
        verify(componentGateway, never()).findAll(anyInt());
        verify(demandGateway, never()).findAll();
        verify(anaSuggestionStore).save(3, response);
    }

    @Test
    @DisplayName("refresh regenerates a different lot from unused shop facts")
    void refresh() {
        stubRichShop();
        List<String> previous = GroundedQuestionGenerator.groundedQuestions(richSnapshot(), 4);
        when(anaSuggestionStore.findByUserId(3)).thenReturn(Optional.of(previous));

        List<String> response = useCase.execute(true);

        assertEquals(4, response.size());
        assertFalse(response.equals(previous));
        String joined = String.join(" ", response);
        assertTrue(joined.contains("Ana")
                || joined.contains("Compressor")
                || joined.contains("Motor")
                || joined.contains("Pedro"));
        for (String shown : previous) {
            assertFalse(response.contains(shown), () -> "repeated " + shown);
        }
        verify(orderGateway, never()).findAll();
        verify(anaSuggestionStore).save(3, response);
    }

    @Test
    @DisplayName("falls back to generic questions when the shop has no facts")
    void emptyShop() {
        when(orderGateway.findOpenRepairs(ShopSnapshotFactory.OPEN_LIMIT)).thenReturn(List.of());
        when(orderGateway.findReadyForPickup(ShopSnapshotFactory.PICKUP_LIMIT)).thenReturn(List.of());
        when(componentGateway.findLowStock(
                ShopSnapshotFactory.LOW_STOCK_MAX,
                ShopSnapshotFactory.STOCK_LIMIT
        )).thenReturn(List.of());
        when(demandGateway.findRecent(ShopSnapshotFactory.DEMAND_LIMIT)).thenReturn(List.of());
        when(announcementGateway.findLastAnnouncement()).thenReturn(Optional.empty());
        when(anaSuggestionStore.findByUserId(3)).thenReturn(Optional.empty());

        List<String> response = useCase.execute(false);

        assertEquals(GroundedQuestionGenerator.groundedQuestions(ShopSnapshot.empty(), 4), response);
    }

    private void stubShop() {
        when(orderGateway.findOpenRepairs(ShopSnapshotFactory.OPEN_LIMIT)).thenReturn(List.of(
                Order.builder()
                        .id(12)
                        .status(OrderStatus.RECEIVED)
                        .user(User.builder().name("Maria").lastName("Souza").build())
                        .orderItems(List.of(
                                OrderItem.builder().type("liquidificador").brand("Mondial").build()
                        ))
                        .build()
        ));
        when(orderGateway.findReadyForPickup(ShopSnapshotFactory.PICKUP_LIMIT)).thenReturn(List.of());
        when(componentGateway.findLowStock(
                ShopSnapshotFactory.LOW_STOCK_MAX,
                ShopSnapshotFactory.STOCK_LIMIT
        )).thenReturn(List.of(
                ComponentPart.builder().name("Resistência").quantity(2L).build()
        ));
        when(demandGateway.findRecent(ShopSnapshotFactory.DEMAND_LIMIT)).thenReturn(List.of(
                Demand.builder()
                        .quantity(1L)
                        .component(ComponentPart.builder().name("Capacitor").build())
                        .order(Order.builder().id(8).build())
                        .build()
        ));
        when(announcementGateway.findLastAnnouncement()).thenReturn(Optional.of(
                Announcement.builder().title("Feriado").build()
        ));
    }

    private void stubRichShop() {
        when(orderGateway.findOpenRepairs(ShopSnapshotFactory.OPEN_LIMIT)).thenReturn(richOpenRepairs());
        when(orderGateway.findReadyForPickup(ShopSnapshotFactory.PICKUP_LIMIT)).thenReturn(richPickups());
        when(componentGateway.findLowStock(
                ShopSnapshotFactory.LOW_STOCK_MAX,
                ShopSnapshotFactory.STOCK_LIMIT
        )).thenReturn(richStock());
        when(demandGateway.findRecent(ShopSnapshotFactory.DEMAND_LIMIT)).thenReturn(richDemands());
        when(announcementGateway.findLastAnnouncement()).thenReturn(Optional.of(
                Announcement.builder().title("Feriado").build()
        ));
    }

    private static ShopSnapshot richSnapshot() {
        List<Order> orders = new ArrayList<>();
        orders.addAll(richOpenRepairs());
        orders.addAll(richPickups());
        return ShopSnapshotFactory.from(
                orders,
                richStock(),
                richDemands(),
                Announcement.builder().title("Feriado").build()
        );
    }

    private static List<Order> richOpenRepairs() {
        return List.of(
                Order.builder()
                        .id(12)
                        .status(OrderStatus.RECEIVED)
                        .user(User.builder().name("Maria").lastName("Souza").build())
                        .orderItems(List.of(
                                OrderItem.builder().type("liquidificador").brand("Mondial").build()
                        ))
                        .build(),
                Order.builder()
                        .id(15)
                        .status(OrderStatus.IN_REPAIR)
                        .user(User.builder().name("Ana").lastName("Costa").build())
                        .orderItems(List.of(
                                OrderItem.builder().type("geladeira").brand("Brastemp").build()
                        ))
                        .build()
        );
    }

    private static List<Order> richPickups() {
        return List.of(
                Order.builder()
                        .id(20)
                        .status(OrderStatus.READY_FOR_PICKUP)
                        .user(User.builder().name("João").lastName("Lima").build())
                        .orderItems(List.of(
                                OrderItem.builder().type("airfryer").brand("Philco").build()
                        ))
                        .build(),
                Order.builder()
                        .id(21)
                        .status(OrderStatus.READY_FOR_PICKUP)
                        .user(User.builder().name("Pedro").lastName("Nunes").build())
                        .orderItems(List.of(
                                OrderItem.builder().type("microondas").brand("Electrolux").build()
                        ))
                        .build()
        );
    }

    private static List<ComponentPart> richStock() {
        return List.of(
                ComponentPart.builder().name("Resistência").quantity(2L).build(),
                ComponentPart.builder().name("Compressor").quantity(1L).build()
        );
    }

    private static List<Demand> richDemands() {
        return List.of(
                Demand.builder()
                        .quantity(1L)
                        .component(ComponentPart.builder().name("Capacitor").build())
                        .order(Order.builder().id(8).build())
                        .build(),
                Demand.builder()
                        .quantity(2L)
                        .component(ComponentPart.builder().name("Motor").build())
                        .order(Order.builder().id(9).build())
                        .build()
        );
    }
}
