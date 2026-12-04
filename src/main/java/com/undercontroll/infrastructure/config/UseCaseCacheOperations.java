package com.undercontroll.infrastructure.config;

import com.undercontroll.application.usecase.analytics.GetMarketAnalyticsService;
import com.undercontroll.application.usecase.announcement.CreateAnnouncementService;
import com.undercontroll.application.usecase.announcement.DeleteAnnouncementService;
import com.undercontroll.application.usecase.announcement.UpdateAnnouncementService;
import com.undercontroll.application.usecase.chat.ConversationReadQuery;
import com.undercontroll.application.usecase.chat.LoadShopSnapshotService;
import com.undercontroll.application.usecase.component.DeleteComponentService;
import com.undercontroll.application.usecase.component.GetComponentsService;
import com.undercontroll.application.usecase.component.RegisterComponentService;
import com.undercontroll.application.usecase.component.UpdateComponentService;
import com.undercontroll.application.usecase.dashboard.GetAverageOrderPriceService;
import com.undercontroll.application.usecase.dashboard.GetProfitMarginService;
import com.undercontroll.application.usecase.dashboard.GetTotalRevenueService;
import com.undercontroll.application.usecase.insights.GetMarketInsightsService;
import com.undercontroll.application.usecase.insights.RunInsightJobService;
import com.undercontroll.application.usecase.order.CreateOrderService;
import com.undercontroll.application.usecase.order.DeleteOrderService;
import com.undercontroll.application.usecase.order.OrderLifecycleService;
import com.undercontroll.application.usecase.order.OrderListingQuery;
import com.undercontroll.application.usecase.order.UpdateOrderService;
import com.undercontroll.application.usecase.stockimport.ConfirmStockImportService;
import com.undercontroll.application.usecase.user.DeleteUserService;
import com.undercontroll.application.usecase.user.GetUserService;
import com.undercontroll.application.usecase.user.UpdateUserService;
import com.undercontroll.application.usecase.component.ManageComponentStockService;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.cache.interceptor.CacheEvictOperation;
import org.springframework.cache.interceptor.CacheOperation;
import org.springframework.cache.interceptor.CacheOperationSource;
import org.springframework.cache.interceptor.CacheableOperation;
import org.springframework.util.ClassUtils;

final class UseCaseCacheOperations implements CacheOperationSource {

    private final Map<Class<?>, Map<String, Collection<CacheOperation>>> operations = new HashMap<>();

    UseCaseCacheOperations() {
        register(ManageComponentStockService.class, "decreaseStock",
                evict("components", "componentsByCategory", "componentsByName", "component"));
        register(ManageComponentStockService.class, "increaseStock",
                evict("components", "componentsByCategory", "componentsByName", "component"));
        register(GetMarketAnalyticsService.class, "execute",
                read("marketAnalytics", "'current'", "", "#result.bucketKey() == null"));
        register(CreateAnnouncementService.class, "execute",
                evict("announcements", "lastAnnouncement"));
        register(DeleteAnnouncementService.class, "execute",
                evict("announcements", "lastAnnouncement"));
        register(UpdateAnnouncementService.class, "execute",
                evict("announcements", "lastAnnouncement"));
        register(ConversationReadQuery.class, "conversations",
                read(ConversationReadQuery.CONVERSATION_PAGES, "#userId + ':v' + #version + ':' + (#cursor == null ? '' : #cursor) + ':' + #limit", "#version >= 0", ""));
        register(ConversationReadQuery.class, "messages",
                read(ConversationReadQuery.MESSAGE_PAGES, "#conversationPk + ':' + (#beforeSeq == null ? 'latest:' + #lastSeq : #beforeSeq) + ':' + #limit", "", ""));
        register(LoadShopSnapshotService.class, "load",
                read("anaShopSnapshot", "'current'", "", ""));
        register(DeleteComponentService.class, "execute",
                evict("components", "componentsByCategory", "componentsByName", "component"));
        register(GetComponentsService.class, "execute",
                read("components", "#category + '-' + #name", "", ""));
        register(RegisterComponentService.class, "execute",
                evict("components", "componentsByCategory", "componentsByName", "component"));
        register(UpdateComponentService.class, "execute",
                evict("components", "componentsByCategory", "componentsByName", "component"));
        register(GetAverageOrderPriceService.class, "execute",
                read("dashboardMetrics", "#period.toString() + '-' + #status.toString() + '-averageOrderPrice'", "", "#result == null"));
        register(GetProfitMarginService.class, "execute",
                read("dashboardMetrics", "#period.toString() + '-' + #status.toString() + '-profitMargin'", "", "#result == null"));
        register(GetTotalRevenueService.class, "execute",
                read("dashboardMetrics", "#period.toString() + '-' + #status.toString() + '-totalRevenue'", "", "#result == null"));
        register(GetMarketInsightsService.class, "execute",
                read("marketInsights", "'current'", "", "#result.state() != T(com.undercontroll.domain.model.insight.InsightReadState).READY"));
        register(RunInsightJobService.class, "execute",
                evict("marketInsights"));
        register(CreateOrderService.class, "execute",
                evict("orders", "ordersByUser", "order", "orderParts", "dashboardMetrics"));
        register(DeleteOrderService.class, "execute",
                evict("orders", "ordersByUser", "order", "orderParts", "dashboardMetrics"));
        register(OrderLifecycleService.class, "transition",
                evict("orders", "ordersByUser", "order", "dashboardMetrics"));
        register(OrderLifecycleService.class, "decide",
                evict("orders", "ordersByUser", "order", "dashboardMetrics"));
        register(OrderListingQuery.class, "list",
                read("orders", "#userId + '-' + #page + '-' + #size + '-' + #includeTechnical", "", ""));
        register(UpdateOrderService.class, "execute",
                evict("orders", "ordersByUser", "order", "orderParts", "dashboardMetrics"));
        register(ConfirmStockImportService.class, "execute",
                evict("components", "componentsByCategory", "componentsByName", "component"));
        register(DeleteUserService.class, "execute",
                evict("users", "customers", "user"));
        register(GetUserService.class, "execute",
                read("user", "#userId", "", ""));
        register(UpdateUserService.class, "execute",
                evict("users", "customers", "user"));
    }

    private void register(Class<?> type, String method, CacheOperation operation) {
        operations.computeIfAbsent(type, ignored -> new HashMap<>()).put(method, List.of(operation));
    }

    @Override
    public boolean isCandidateClass(Class<?> targetClass) {
        return operations.containsKey(ClassUtils.getUserClass(targetClass));
    }

    @Override
    public Collection<CacheOperation> getCacheOperations(Method method, Class<?> targetClass) {
        Class<?> type = targetClass == null ? method.getDeclaringClass() : ClassUtils.getUserClass(targetClass);
        return operations.getOrDefault(type, Map.of()).get(method.getName());
    }

    private static CacheableOperation read(String cache, String key, String condition, String unless) {
        CacheableOperation.Builder builder = new CacheableOperation.Builder();
        builder.setCacheName(cache);
        builder.setKey(key);
        builder.setCondition(condition);
        builder.setUnless(unless);
        return builder.build();
    }

    private static CacheEvictOperation evict(String... caches) {
        CacheEvictOperation.Builder builder = new CacheEvictOperation.Builder();
        builder.setCacheNames(caches);
        builder.setCacheWide(true);
        return builder.build();
    }
}
