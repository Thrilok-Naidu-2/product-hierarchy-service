package com.marksandspencer.producthierarchy.testutils;

import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;

import java.util.ArrayList;
import java.util.List;

public class NodeValueFactory {

    public static String buildPostBodyRequestValues(final List<NodeTaxCode> nodeTaxCodes) {
        StringBuilder s = new StringBuilder();
        s.append("[{");

        if (nodeTaxCodes != null && !nodeTaxCodes.isEmpty()) {
            for (NodeTaxCode nodeTaxCode : nodeTaxCodes) {
                s.append("\"nodeId\":\"").append(nodeTaxCode.getNodeId()).append("\",\"taxCode\":\"").append(nodeTaxCode.getTaxCode()).append("\"},{");
            }
        }
        String finalStr = s.substring(0, s.length() - 2);
        finalStr = finalStr.concat("]");

        return finalStr;
    }

    public static List<NodeTaxCode> buildTestChildValues(int noOfValues) {
        List<NodeTaxCode> nodeTaxCodes = new ArrayList<>();

        for (int i = 0 ; i < noOfValues; i++) {
            NodeTaxCode nodeTaxCode = new NodeTaxCode("nodeId" + i , "taxCode" + i);
            nodeTaxCodes.add(nodeTaxCode);
        }

        return nodeTaxCodes;
    }

}
