package com.marksandspencer.producthierarchy.factory;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;

public class NodeCharacteristicsFactory {
    public static NodeCharacteristics getNodeCharacteristics() {
        return new NodeCharacteristics("F8-FD", true, true, "75", null);
    }
}