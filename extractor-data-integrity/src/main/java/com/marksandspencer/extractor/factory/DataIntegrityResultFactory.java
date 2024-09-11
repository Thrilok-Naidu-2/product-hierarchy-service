package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.helper.product.DataReconciliationHelper;

import java.util.ArrayList;
import java.util.List;

public class DataIntegrityResultFactory {

    public static List<DataIntegrityResult> createDataIntegrityResultsList() {

        List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();
        dataIntegrityResults.add(createDataIntegrityResult("ZSDB_FDS", "0000001261199274"));
        dataIntegrityResults.add(createDataIntegrityResult("ZSDB_FDS", "0000001261199275"));
        return dataIntegrityResults;
    }

    private static DataIntegrityResult createDataIntegrityResult(String iDocType, String idocNum) {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        dataIntegrityResult.setStartTime(DataReconciliationHelper.getInstantForDateTime("27.06.2018 10:54:00", "dd.MM.yyyy HH:mm:ss"));
        dataIntegrityResult.setEndTime(DataReconciliationHelper.getInstantForDateTime("29.06.2018 11:40:56", "dd.MM.yyyy HH:mm:ss"));
        dataIntegrityResult.setSourceTransactionId(iDocType + "_" + idocNum);
        return dataIntegrityResult;
    }
}
