package com.marksandspencer.extractor.kafka.ksql;

import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.Collections;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Component
public class ProductHierarchyFullDocEventPullQuery {

    private static final String ID = "ID";

    private static final String SUBJECT = "SUBJECT";

    @Value("${ksqlDB.productHierarchyFullDocumentEventStream}")
    private String productHierarchyFullDocumentEventStream;

    public static final String DEL_EVENT_PULL_QUERY_SQL_1 = "SELECT SUBJECT FROM ";

    public static final String DEL_EVENT_PULL_QUERY_SQL_2 = " WHERE ROWTIME > ";

    public static final String DEL_EVENT_PULL_QUERY_SQL_3 = " AND ROWTIME < ";

    public static final String DEL_EVENT_PULL_QUERY_SQL_4 = " AND TYPE = 'enterpriseservices.producthierarchy.all.deleted';";

    public static final String PULL_QUERY_SQL_1 = "SELECT LEVEL,ID FROM ";

    public static final String PULL_QUERY_SQL_2 = " WHERE ROWTIME > ";

    public static final String PULL_QUERY_SQL_3 = " AND ROWTIME < ";

    public static final String PULL_QUERY_SQL_4 = " AND TYPE != 'enterpriseservices.producthierarchy.all.deleted'";

    public static final String LEVEL = "LEVEL";

    public static final String EVENT_SUBJECT = "/api/producthierarchy/v1/id/";

    @Autowired
    Client ksqlDbClient;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public Map<String, List<String>> getProductHierarchyFullDocEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(PULL_QUERY_SQL_1).append(productHierarchyFullDocumentEventStream).append(PULL_QUERY_SQL_2).append(startTime)
                .append(PULL_QUERY_SQL_3).append(endTime).append(PULL_QUERY_SQL_4).append(";").toString();
        Map<String, List<String>> streamDataMap = new HashMap<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = ksqlDbClient.executeQuery(pullQuerySql, properties).get();
            streamDataMap = streamData.stream().map(row -> row.asObject()).collect(
                    Collectors
                            .groupingBy(
                                    obj -> obj.getString(LEVEL),
                                    Collectors
                                            .mapping(
                                                    obj1 -> obj1.getString(ID),
                                                    Collectors
                                                            .toList())));
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Event recon failed", e);
        }
        logger.info("streamDataMap size non Deleted Events:" + streamDataMap.size());
        return streamDataMap;
    }

    public List<String> getDelProductHierarchyFullDocEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(DEL_EVENT_PULL_QUERY_SQL_1).append(productHierarchyFullDocumentEventStream).append(DEL_EVENT_PULL_QUERY_SQL_2).append(startTime)
                .append(DEL_EVENT_PULL_QUERY_SQL_3).append(endTime).append(DEL_EVENT_PULL_QUERY_SQL_4).toString();
        List<String> streamDataMap = new ArrayList<>();
        Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
        try {
            List<Row> streamData = ksqlDbClient.executeQuery(pullQuerySql, properties).get();
            streamDataMap = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(SUBJECT)
                    .substring(obj1.getString(SUBJECT).indexOf(EVENT_SUBJECT) + EVENT_SUBJECT.length())).collect(Collectors.toList());
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Event recon failed", e);
        }
        logger.info("streamDataMap size for Delete Event:" + streamDataMap.size());
        return streamDataMap;
    }
}
