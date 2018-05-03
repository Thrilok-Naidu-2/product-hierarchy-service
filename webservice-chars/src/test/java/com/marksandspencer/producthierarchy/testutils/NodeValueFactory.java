package com.marksandspencer.producthierarchy.testutils;

import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIdTaxCode;

import java.util.ArrayList;
import java.util.List;

public class NodeValueFactory {

    public static String buildPostBodyRequestValues(List<NodeIdTaxCode> nodeIdTaxCodes) {
        StringBuilder s = new StringBuilder();
        s.append("[{");

        if (nodeIdTaxCodes != null && !nodeIdTaxCodes.isEmpty()) {
            for (NodeIdTaxCode nodeIdTaxCode : nodeIdTaxCodes) {
                s.append("\"nodeId\":\"").append(nodeIdTaxCode.getNodeId()).append("\",\"taxCode\":\"").append(nodeIdTaxCode.getTaxCode()).append("\"},{");
            }
        }
        String finalStr = s.substring(0, s.length() - 2);
        finalStr = finalStr.concat("]");

        return finalStr;
    }

    public static List<NodeIdTaxCode> buildTestChildValues(int noOfValues) {
        List<NodeIdTaxCode> nodeIdTaxCodes = new ArrayList<>();

        for (int i = 0 ; i < noOfValues; i++) {
            NodeIdTaxCode nodeIdTaxCode = new NodeIdTaxCode("nodeId" + i , "taxCode" + i);
            nodeIdTaxCodes.add(nodeIdTaxCode);
        }

        return nodeIdTaxCodes;
    }

}
