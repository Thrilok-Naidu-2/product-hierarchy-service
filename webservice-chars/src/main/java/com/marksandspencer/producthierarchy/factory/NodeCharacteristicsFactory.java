package com.marksandspencer.producthierarchy.factory;

import com.marksandspencer.producthierarchy.domain.HospitalityIndicator;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.StaffDiscountIndicator;

public class NodeCharacteristicsFactory {
    public static NodeCharacteristics getNodeCharacteristics() {
        return new NodeCharacteristics("F8-FD", StaffDiscountIndicator.M, true, "75", null, HospitalityIndicator.HOSPITALITY, "YN");
    }
}