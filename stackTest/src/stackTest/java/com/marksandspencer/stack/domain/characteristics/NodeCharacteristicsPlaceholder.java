package com.marksandspencer.stack.domain.characteristics;

import com.marksandspencer.stack.domain.Placeholder;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "#{applicationConfig.getCharacteristicsCollectionName()}")
public class NodeCharacteristicsPlaceholder extends Placeholder {

    private List<NodeAttributePlaceholder> attributes;

    public List<NodeAttributePlaceholder> getAttributes() {
        return attributes;
    }

}
