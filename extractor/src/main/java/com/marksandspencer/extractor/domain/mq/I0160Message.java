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

        @XStreamAlias("CreatedTimeStamp")
        private String createdtimeStamp;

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

        public String getCreatedtimeStamp() {
            return createdtimeStamp;
        }

        public void setCreatedtimeStamp(String createdtimeStamp) {
            this.createdtimeStamp = createdtimeStamp;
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
        @XStreamAlias("createtimeStamp")
        private String createdtimeStamp;

        public String getCreatedtimeStamp() { return createdtimeStamp; }

        public void setCreatedtimeStamp(String createdtimeStamp) { this.createdtimeStamp = createdtimeStamp; }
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

        @XStreamAlias("HierLevel")
        private String hierLevel;

        @XStreamAlias("HierNode")
        private String hierNode;

        @XStreamAlias("ParentNode")
        private String parentNode;

        @XStreamImplicit(itemFieldName = "ArtHierNodeText")
        private List<ArtHierNodeText> artHierNodeTexts;

        public void setHierNode(final String hierNode) {
            this.hierNode = hierNode;
        }

        public String getHierNode() {
            return hierNode;
        }

        public void setHierLevel(final String hierLevel) {
            this.hierLevel = hierLevel;
        }

        public String getHierLevel() {
            return hierLevel;
        }

        public void setParentNode(final String parentNode) {
            this.parentNode = parentNode;
        }

        public String getParentNode() {
            return parentNode;
        }

        public List<ArtHierNodeText> getArtHierNodeTexts() {
            return artHierNodeTexts;
        }

        public void setArtHierNodeTexts(final List<ArtHierNodeText> artHierNodeTexts) {
            this.artHierNodeTexts = artHierNodeTexts;
        }
    }

    public static class ArtHierNodeText {
        @XStreamAlias("LongText")
        private String longText;

        @XStreamAlias("LangKey")
        private String langKey;

        @XStreamAlias("LangKeyISO")
        private String langKeyIso;

        public String getLongText() {
            return longText;
        }

        public void setLongText(String longText) {
            this.longText = longText;
        }

        public String getLangKey() {
            return langKey;
        }

        public void setLangKey(String langKey) {
            this.langKey = langKey;
        }

        public String getLangKeyIso() {
            return langKeyIso;
        }

        public void setLangKeyIso(String langKeyIso) {
            this.langKeyIso = langKeyIso;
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
