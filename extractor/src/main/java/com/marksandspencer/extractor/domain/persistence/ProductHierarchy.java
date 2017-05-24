package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.javers.core.metamodel.annotation.DiffIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder(
        {
        "childNode",
        "parentNode"
        })
@XmlType(propOrder =
        {
        "childNode",
        "parentNode"
        })
@XmlRootElement(name = "ArtHierId")
// This is the annotation for MongoDB
@Document(collection = "ProductHierarchy")
public class ProductHierarchy {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */
    @JsonProperty
    @XStreamAlias("ChildNode")
    @Id
    private Node childNode;

    @JsonProperty
    @XStreamAlias("ParentNode")
    private Node parentNode;

    public Node getChildNode() {
        return childNode;
    }

    public void setChildNode(final Node childNode) {
        this.childNode = childNode;
    }

    public void setParentNode(final Node parentNode) {
        this.parentNode = parentNode;
    }

    public Node getParentNode() {
        return parentNode;
    }


    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return false;



    }

    /*@Override
    public int hashCode() {
        int result = getArticleNo() != null ? getArticleNo().hashCode() : 0;
        result = 31 * result + (getParentArticleNo() != null ? getParentArticleNo().hashCode() : 0);
        result = 31 * result + (getArticleType() != null ? getArticleType().hashCode() : 0);
        result = 31 * result + (getMerchandiseCat() != null ? getMerchandiseCat().hashCode() : 0);
        result = 31 * result + (getArticleCategory() != null ? getArticleCategory().hashCode() : 0);
        result = 31 * result + (getCreatedTimestamp() != null ? getCreatedTimestamp().hashCode() : 0);
        result = 31 * result + (getCreatedOn() != null ? getCreatedOn().hashCode() : 0);
        result = 31 * result + (getLastChange() != null ? getLastChange().hashCode() : 0);
        result = 31 * result + (getWeight() != null ? getWeight().hashCode() : 0);
        result = 31 * result + (getArticleDescription() != null ? getArticleDescription().hashCode() : 0);
        result = 31 * result + (getBarcode() != null ? getBarcode().hashCode() : 0);
        result = 31 * result + (getStatus() != null ? getStatus().hashCode() : 0);
        result = 31 * result + (getStrokeNumber() != null ? getStrokeNumber().hashCode() : 0);
        return result;
    }*/

    /*@Override
    public String toString() {
        return "Product{"
                + "articleNo='" + articleNo + '\''
                + ", parentArticleNo='" + parentArticleNo + '\''
                + ", articleType='" + articleType + '\''
                + ", merchandiseCat='" + merchandiseCat + '\''
                + ", articleCategory='" + articleCategory + '\''
                + ", createdTimestamp=" + createdTimestamp
                + ", createdOn=" + createdOn
                + ", lastChange=" + lastChange
                + ", weight='" + weight + '\''
                + ", articleDescription='" + articleDescription + '\''
                + ", barcode='" + barcode + '\''
                + ", status='" + status + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + '}';
    }*/
}
