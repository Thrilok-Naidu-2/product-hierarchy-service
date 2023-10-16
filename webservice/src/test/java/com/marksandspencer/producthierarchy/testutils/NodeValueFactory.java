package com.marksandspencer.producthierarchy.testutils;

public class NodeValueFactory {

    public static String buildPostBodyRequestValues(String ... childValues) {
        StringBuilder s = new StringBuilder();
        s.append("{\"nodeIds\":[\"");

        if (childValues != null) {
            for (String nodeValue : childValues) {
                s.append(nodeValue).append("\",\"");
            }
        }
        String finalStr = s.substring(0, s.length() - 2);
        finalStr = finalStr.concat("]}");

        return finalStr;

    }

    public static String[] buildTestChildValues(int noOfValues) {
        String[] nodeValues = new String[noOfValues];

        for (int i = 0 ; i < noOfValues; i++) {
            nodeValues[i] = "node" + i;
        }

        return nodeValues;
    }
}
