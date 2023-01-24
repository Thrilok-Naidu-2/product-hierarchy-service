package com.marksandspencer.extractor.kafka.ksql;

import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ProductHierarchyCharsFullDocKsqlRepo {

    private static final String ID = "HIERNODE";

    private static final String SUBJECT = "SUBJECT";

    @Value("${ksqlDB.productHierarchyCharsFullDocumentEventStream}")
    private String productHierarchyCharsFullDocumentEventStream;

    public static final String PULL_QUERY_SQL_1 = "SELECT HIERNODE FROM ";

    public static final String PULL_QUERY_SQL_2 = " WHERE ROWTIME > ";

    public static final String PULL_QUERY_SQL_3 = " AND ROWTIME < ";

    public static final String PULL_QUERY_SQL_4 = " AND TYPE != 'enterpriseservices.producthierarchy.all.deleted'";

    public static final String DEL_EVENT_PULL_QUERY_SQL_1 = "SELECT SUBJECT FROM ";

    public static final String DEL_EVENT_PULL_QUERY_SQL_2 = " WHERE ROWTIME > ";

    public static final String DEL_EVENT_PULL_QUERY_SQL_3 = " AND ROWTIME < ";

    public static final String DEL_EVENT_PULL_QUERY_SQL_4 = " AND TYPE = 'enterpriseservices.producthierarchy.all.deleted';";

    public static final String LEVEL = "LEVEL";

    public static final String EVENT_SUBJECT = "/api/producthierarchy/v1/id/";


    @Autowired
    Client ksqlDbClient;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public List<String> getProductHierarchyCharsFullDocEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(PULL_QUERY_SQL_1).append(productHierarchyCharsFullDocumentEventStream).append(PULL_QUERY_SQL_2).append(startTime)
                .append(PULL_QUERY_SQL_3).append(endTime).append(PULL_QUERY_SQL_4).append(";").toString();
        List<String> streamDataMap = new ArrayList<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = ksqlDbClient.executeQuery(pullQuerySql, properties).get();
            streamDataMap = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(ID)).collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Event recon failed", e);
        }
        logger.info("streamDataMap size:" + streamDataMap.size());
        return streamDataMap;
    }

    public List<String> getDelProductHierarchyCharsFullDocEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(DEL_EVENT_PULL_QUERY_SQL_1).append(productHierarchyCharsFullDocumentEventStream).append(DEL_EVENT_PULL_QUERY_SQL_2).append(startTime)
                .append(DEL_EVENT_PULL_QUERY_SQL_3).append(endTime).append(DEL_EVENT_PULL_QUERY_SQL_4).toString();
        List<String> streamDataList = new ArrayList<>();
        Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
        try {
            List<Row> streamData = ksqlDbClient.executeQuery(pullQuerySql, properties).get();
            streamDataList = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(SUBJECT)
                    .substring(obj1.getString(SUBJECT).indexOf(EVENT_SUBJECT) + EVENT_SUBJECT.length())).collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Event recon failed", e);
        }
        logger.info("streamDataMap size for Delete Event:" + streamDataList.size());
        return streamDataList;
    }
}
