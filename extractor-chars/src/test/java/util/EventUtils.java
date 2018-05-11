package util;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.utils.files.FileUtils;

public class EventUtils {

    public static  String buildEventMessage(String eventMessageUrl) {

        JsonNode jsonNode = FileUtils.getJsonFromFile(eventMessageUrl);
        return jsonNode.toString();
    }


}
