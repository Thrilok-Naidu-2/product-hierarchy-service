package com.marksandspencer.extractor.domain.mq;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.util.List;


@XStreamAlias("MnSDocument")
public class I0160Message {

    @XStreamAlias("Header")
    private Header header;

    @XStreamAlias("Payload")
    private Payload payload;

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private String createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        @XStreamAlias("IntegrationExtension")
        private IntegrationExtension integrationExtension;

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final String createdAt) {
            this.createdAt = createdAt;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(String messageId) {
            this.messageId = messageId;
        }

        public IntegrationExtension getIntegrationExtension() {
            return integrationExtension;
        }

        public void setIntegrationExtension(IntegrationExtension integrationExtension) {
            this.integrationExtension = integrationExtension;
        }
    }

    public static class Payload {
        @XStreamAlias("ArtHierId")
        private ArtHierId artHierId;


        public ArtHierId getArtHierId() {
            return artHierId;
        }

        public void setArtHierId(final ArtHierId artHierId) {
            this.artHierId = artHierId;
        }
    }

    public static class IntegrationExtension {
        @XStreamAlias("IDocNum")
        private String iDocNum;

        public String getiDocNum() {
            return iDocNum;
        }

        public void setiDocNum(String iDocNum) {
            this.iDocNum = iDocNum;
        }

        @XStreamAlias("createdtimeStamp")
        private String createdtimeStamp;

        public String getCreatedtimeStamp() { return createdtimeStamp; }

        public void setCreatedtimeStamp(String createdtimeStamp) { this.createdtimeStamp = createdtimeStamp; }
    }
    }

    public static class ArtHierId {

        @XStreamAlias("HierId")
        private String hierId;

        @XStreamImplicit(itemFieldName = "ArtHierNode")
        private List<ArtHierNode> artHierNode;


        public List<ArtHierNode> getArtHierNode() {
            return artHierNode;
        }

        public void setArtHierNode(final List<ArtHierNode> artHierNode) {
            this.artHierNode = artHierNode;
        }

        public String getHierId() {
            return hierId;
        }

        public void setHierId(final String hierId) {
            this.hierId = hierId;
        }
    }

    public static class ArtHierNode {

        @XStreamAlias("HierNode")
        private String hierNode;

        @XStreamImplicit(itemFieldName = "ArtHierNodeAttributes")
        private List<ArtHierNodeAttributes> artHierNodeAttributes;

        public String getHierNode() {
            return hierNode;
        }

        public void setHierNode(String hierNode) {
            this.hierNode = hierNode;
        }

        public List<ArtHierNodeAttributes> getArtHierNodeAttributes() {
            return artHierNodeAttributes;
        }

        public void setArtHierNodeAttributes(List<ArtHierNodeAttributes> artHierNodeAttributes) {
            this.artHierNodeAttributes = artHierNodeAttributes;
        }
    }

    public static class ArtHierNodeAttributes {

        @XStreamAlias("AttGroup")
        private String attGroup;

        @XStreamAlias("AttName")
        private String attName;

        @XStreamAlias("AttValue")
        private String attValue;

        public String getAttGroup() {
            return attGroup;
        }

        public void setAttGroup(String attGroup) {
            this.attGroup = attGroup;
        }

        public String getAttName() {
            return attName;
        }

        public void setAttName(String attName) {
            this.attName = attName;
        }

        public String getAttValue() {
            return attValue;
        }

        public void setAttValue(String attValue) {
            this.attValue = attValue;
        }
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(final Header header) {
        this.header = header;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(final Payload payload) {
        this.payload = payload;
    }
}
