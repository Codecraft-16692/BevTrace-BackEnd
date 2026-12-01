package com.codecraft.bevtrace.platform.analytics.interfaces.rest.transform;

import com.codecraft.bevtrace.platform.analytics.domain.model.valueobjects.Indicators;
import com.codecraft.bevtrace.platform.analytics.interfaces.rest.resources.IndicatorsResource;

/**
 * Builds the resource of the indicators of a period.
 */
public final class IndicatorsResourceFromValueObjectAssembler {

    private IndicatorsResourceFromValueObjectAssembler() {
    }

    public static IndicatorsResource toResourceFromValueObject(Indicators indicators) {
        return new IndicatorsResource(indicators.otif(), indicators.fillRate(), indicators.eri(),
                indicators.inventoryRotation(), indicators.shrinkageRate(), indicators.hasData());
    }
}
