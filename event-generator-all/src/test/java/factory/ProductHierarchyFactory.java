package factory;

import com.marksandspencer.extractor.domain.LanguageDescription;
import com.marksandspencer.extractor.domain.NodeData;
import com.marksandspencer.extractor.domain.event.ProductHierarchyEvent;
import com.marksandspencer.extractor.domain.kafka.ProductHierarchyNode;
import com.marksandspencer.extractor.domain.kafka.RawProductHierarchyEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ProductHierarchyFactory {

    private static final String DATA = "82601BFF15000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303030303630313934393136000004";

    private static final String OPERATION_TYPE = "replace";

    private static final String DEFAULT_PRODUCT_HIERARCHY_ID = "F2-FD";

    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.product.all";

    private static final String SOURCE = "/api/producthierarchy/v1";

    private static final String SUBJECT = "/api/producthierarchy/v1/id/";

    private static final String CONTENT_TYPE = "application/json";


    private static final String VALUE = "F2-FD";

    private static final String DESCRIPTION = "Food";

    private static final String LEVEL = "02";

    private static final String PARENT_DESCRIPTION = "Marks and Spencer";

    private static final String PARENT_VALUE = "MS";

    private static final String PARENT_LEVEL = "01";

    private static final String IDOC = "0000003935588629";

    public static RawProductHierarchyEvent buildRawProductHierarchyEvent() {

        RawProductHierarchyEvent rawProductHierarchyEvent = new RawProductHierarchyEvent();
        RawProductHierarchyEvent.ClusterTime clusterTime = new RawProductHierarchyEvent.ClusterTime();
        RawProductHierarchyEvent.ClusterTimeStamp clusterTimeStamp = new RawProductHierarchyEvent.ClusterTimeStamp();
        clusterTimeStamp.setT(1612447509L);
        clusterTime.setClusterTimeStamp(clusterTimeStamp);
        rawProductHierarchyEvent.setClusterTime(clusterTime);
        RawProductHierarchyEvent.DocumentKey documentKey = new RawProductHierarchyEvent.DocumentKey();
        documentKey.setId(DEFAULT_PRODUCT_HIERARCHY_ID);
        rawProductHierarchyEvent.setDocumentKey(documentKey);
        com.marksandspencer.extractor.domain.kafka.ProductHierarchyNode fullDocument = buildFullDocument();
        rawProductHierarchyEvent.setFullDocument(fullDocument);
        RawProductHierarchyEvent.IdData idData = new RawProductHierarchyEvent.IdData();
        idData.setData(DATA);
        rawProductHierarchyEvent.setId(idData);
        rawProductHierarchyEvent.setOperationType(OPERATION_TYPE);
        return rawProductHierarchyEvent;
    }

    private static ProductHierarchyNode buildFullDocument() {
        com.marksandspencer.extractor.domain.kafka.ProductHierarchyNode productHierarchyNode = new com.marksandspencer.extractor.domain.kafka.ProductHierarchyNode();
        productHierarchyNode.setId(VALUE);
        final List<NodeData> parents = new ArrayList<>();
        NodeData parentNodeDate = new NodeData();
        parentNodeDate.setDescription(PARENT_DESCRIPTION);
        parentNodeDate.setValue(PARENT_VALUE);
        parentNodeDate.setLevel(PARENT_LEVEL);
        LanguageDescription parentLanguageDescription = new LanguageDescription();
        parentLanguageDescription.setDescription("Marks and Spencer");
        parentLanguageDescription.setLanguage("EN");
        List<LanguageDescription> parentLanguageDescriptions = new ArrayList<>();
        parentLanguageDescriptions.add(parentLanguageDescription);
        parentNodeDate.setDescriptions(parentLanguageDescriptions);
        parents.add(parentNodeDate);
        productHierarchyNode.setParents(parents);
        LanguageDescription languageDescription = new LanguageDescription();
        languageDescription.setDescription("Food");
        languageDescription.setLanguage("EN");
        List<LanguageDescription> languageDescriptions = new ArrayList<>();
        languageDescriptions.add(languageDescription);
        productHierarchyNode.setDescriptions(languageDescriptions);
        productHierarchyNode.setLevel(LEVEL);
        productHierarchyNode.setDescription(DESCRIPTION);
        productHierarchyNode.setSourceTransactionId(IDOC);
        return productHierarchyNode;
    }

    private static com.marksandspencer.extractor.domain.event.ProductHierarchyNode buildData() {

        com.marksandspencer.extractor.domain.event.ProductHierarchyNode productHierarchyNode = new com.marksandspencer.extractor.domain.event.ProductHierarchyNode();
        productHierarchyNode.setValue(VALUE);
        final List<NodeData> parents = new ArrayList<>();
        NodeData parentNodeDate = new NodeData();
        parentNodeDate.setDescription(PARENT_DESCRIPTION);
        parentNodeDate.setValue(PARENT_VALUE);
        parentNodeDate.setLevel(PARENT_LEVEL);
        LanguageDescription parentLanguageDescription = new LanguageDescription();
        parentLanguageDescription.setDescription("Marks and Spencer");
        parentLanguageDescription.setLanguage("EN");
        List<LanguageDescription> parentLanguageDescriptions = new ArrayList<>();
        parentLanguageDescriptions.add(parentLanguageDescription);
        parentNodeDate.setDescriptions(parentLanguageDescriptions);
        parents.add(parentNodeDate);
        productHierarchyNode.setParents(parents);
        LanguageDescription languageDescription = new LanguageDescription();
        languageDescription.setDescription("Food");
        languageDescription.setLanguage("EN");
        List<LanguageDescription> languageDescriptions = new ArrayList<>();
        languageDescriptions.add(languageDescription);
        productHierarchyNode.setDescriptions(languageDescriptions);
        productHierarchyNode.setLevel(LEVEL);
        productHierarchyNode.setDescription(DESCRIPTION);
        return productHierarchyNode;
    }

    public static ProductHierarchyEvent buildProductHierarchyEvent() {
        ProductHierarchyEvent productHierarchyEvent = new ProductHierarchyEvent();
        productHierarchyEvent.setDatacontenttype(CONTENT_TYPE);
        productHierarchyEvent.setId(DATA);
        productHierarchyEvent.setSource(SOURCE);
        productHierarchyEvent.setSpecversion(SPEC_VERSION);
        final Instant instant = Instant.parse("2021-02-05T17:40:36Z");
        productHierarchyEvent.setTime(instant);
        productHierarchyEvent.setType(TYPE);
        productHierarchyEvent.setSubject(SUBJECT);
        productHierarchyEvent.setIdoc(IDOC);
        com.marksandspencer.extractor.domain.event.ProductHierarchyNode productHierarchyNode = buildData();
        productHierarchyEvent.setData(productHierarchyNode);
        return productHierarchyEvent;
    }
}
