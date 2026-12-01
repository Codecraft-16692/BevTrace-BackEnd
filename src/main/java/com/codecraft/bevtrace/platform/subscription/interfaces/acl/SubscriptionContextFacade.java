package com.codecraft.bevtrace.platform.subscription.interfaces.acl;

import com.codecraft.bevtrace.platform.subscription.application.queryservices.SubscriptionQueryService;
import com.codecraft.bevtrace.platform.subscription.domain.model.aggregates.Subscription;
import com.codecraft.bevtrace.platform.subscription.domain.model.queries.GetAllSubscriptionsQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The only door other contexts use to ask the subscription context about the plan of a user.
 */
@Service
@Transactional(readOnly = true)
public class SubscriptionContextFacade {

    /**
     * Subscription of a user.
     *
     * @param id                 subscription
     * @param userId             subscribed user
     * @param planCode           code of the plan
     * @param billingCycle       MONTHLY or YEARLY
     * @param status             PENDING, ACTIVE, PAST_DUE or CANCELLED
     * @param current            true while the subscription gives access to the platform
     * @param currentPeriodEnd   end of the paid period
     */
    public record SubscriptionView(Long id, Long userId, String planCode, String billingCycle, String status,
                                   boolean current, Instant currentPeriodEnd) {
    }

    private final SubscriptionQueryService subscriptions;

    public SubscriptionContextFacade(SubscriptionQueryService subscriptions) {
        this.subscriptions = subscriptions;
    }

    /**
     * Subscription of the user that currently gives access to the platform, if any.
     */
    public Optional<SubscriptionView> currentSubscriptionOf(Long userId) {
        var query = new GetAllSubscriptionsQuery(Map.of("userId", List.of(String.valueOf(userId))), null, null, null);
        return subscriptions.handle(query).stream()
                .filter(Subscription::isCurrent)
                .findFirst()
                .map(SubscriptionContextFacade::view);
    }

    public boolean hasCurrentSubscription(Long userId) {
        return currentSubscriptionOf(userId).isPresent();
    }

    private static SubscriptionView view(Subscription subscription) {
        return new SubscriptionView(subscription.getId(), subscription.getUserId(), subscription.getPlanCode(),
                subscription.getBillingCycle().name(), subscription.getStatus().name(), subscription.isCurrent(),
                subscription.getCurrentPeriodEnd());
    }
}
