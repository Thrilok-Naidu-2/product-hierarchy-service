package com.marksandspencer.extractor.factory;

import com.marksandspencer.helper.FileUtils;
import org.springframework.stereotype.Component;



@Component
public class ProductHierarchyFactory {
    private static final String i0160Message_insertMessage = "partial_extract.xml";

    private static final String i0160Message_updateMessage = "sample-producthierarchy.xml";

    private static final String i0160Message_deleteMessage = "partial_extract_delete.xml";

    private static final String i0160Message_outOfSequenceMessage = "partial_extract_out_of_sequence.xml";

    private static final String i0160Message_insertMessageWithoutAuditParams = "partial_extract_without_audit_params.xml";

    private static final String i0160Message_newChildAddedMessage = "partial_extract_child_added.xml";

    public static String getI0160Message_CompleteMessage() {
        return  FileUtils.readFile(i0160Message_insertMessage);
    }

    public static String getI0160Message_updateMessage() {
        return FileUtils.readFile(i0160Message_updateMessage);
    }

    public static String getI0160Message_deleteMessage() {
        return FileUtils.readFile(i0160Message_deleteMessage);
    }

    public static String getI0160Message_outOfSequenceMessage() {
        return FileUtils.readFile(i0160Message_outOfSequenceMessage);
    }

    public static String getI0160Message_CompleteMessageWithoutAuditParams() {
        return FileUtils.readFile(i0160Message_insertMessageWithoutAuditParams);
    }

    public static String getI0160Message_newChildAdded() {
        return FileUtils.readFile(i0160Message_newChildAddedMessage);
    }

}
