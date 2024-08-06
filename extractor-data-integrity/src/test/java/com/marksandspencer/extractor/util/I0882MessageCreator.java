package com.marksandspencer.extractor.util;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.helper.product.ParserUtils;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;

public class I0882MessageCreator {

    public static final String FILE_NAME_LOCATION_MANIFEST = "sample-I0006-manifest.xml";

    public static final String FILE_NAME_PRODUCT_HIERARCHY_MANIFEST = "sample-I0160-manifest.xml";

    public static final String FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_MD_INTERFACE_MISSING = "sample-I0160-manifest-mdinterface-missing.xml";

    private static final String FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_MDHEADER_MISSING = "sample-I0160-manifest-mdheader-missing.xml";

    private static final String FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_INVALID_DATE_RANGE = "sample-I0160-manifest-invalid-daterange.xml";

    private static final String FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0160-manifest-daterange-exceeds-maximum.xml";

    public static XStream xStream = XStreamFactory.buildXStream(I0882Message.class);

    static {
        //Setting the permission type for xstream security library
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0882Message.class});
    }

    public static I0882Message createBareMinimumI0882Message() {
        String xml = FileUtils.readFile(FILE_NAME_PRODUCT_HIERARCHY_MANIFEST);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message createI0882MessageWithoutMdInterface() {
        String xml = FileUtils.readFile(FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_MD_INTERFACE_MISSING);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message createI0882MessageWithoutMdHeader() {
        String xml = FileUtils.readFile(FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_MDHEADER_MISSING);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message createI0882MessageWithInvalidDateRange() {
        String xml = FileUtils.readFile(FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_INVALID_DATE_RANGE);
        return (I0882Message) xStream.fromXML(xml);
    }


    public static I0882Message createI0882MessageWithDateRangeExceedsMaximum() {
        String xml = FileUtils.readFile(FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_DATE_RANGE_EXCEEDS_MAXIMUM);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message.MdInterface getMdInterface(final I0882Message productMessage, final int index) {
        return ParserUtils.getMdHeaderFromI0882Message(productMessage).getMdInterfaces().get(index);
    }

    public static I0882Message createBareMinimumI0882MessageForI0006() {
        String xml = FileUtils.readFile(FILE_NAME_LOCATION_MANIFEST);
        return (I0882Message) xStream.fromXML(xml);
    }

}
