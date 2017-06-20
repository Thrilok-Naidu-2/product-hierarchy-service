package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;

@Service
public class DataExtractServiceImpl implements DataExtractService {

    private final ProductHierarchyRepository productHierarchyRepository;

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final CloudBlobService cloudBlobService;

    private final ExtractUtility extractUtility;

    @Value("${blob.extractInterval}")
    private int extractInterval;

    @Autowired
    public DataExtractServiceImpl(
            final ProductHierarchyRepository productHierarchyRepository,
            final DataExtractStatusRepository dataExtractStatusRepository,
            final CloudBlobService cloudBlobService,
            final ExtractUtility extractUtility) {
        this.productHierarchyRepository = productHierarchyRepository;
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.cloudBlobService = cloudBlobService;
        this.extractUtility = extractUtility;
    }

    @Async
    @Override
    public Future<String> extractData() {
        try {
            setExtractionStatus(STARTED);
            final List<ProductHierarchyNode> productHierarchyNodes = getProductHierarchyNodes();
            final String jsonExtract = extractUtility.createJsonFile(productHierarchyNodes);
            cloudBlobService.uploadDataExtract(jsonExtract);
            setExtractionStatus(COMPLETED);

        } catch (IOException e) {
            throw new NoExtractCreatedException(e.getMessage());
        }
        return new AsyncResult<>("");
    }

    @Override
    public boolean isDataExtractionRunning() {
        final DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus != null && dataExtractStatus.getExtractStatus().equals(STARTED)) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean needNewExtract() {
        boolean status = true;
        final DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus != null) {
            final Instant lastExtractDateTime = dataExtractStatus.getExtractTime();
            final Instant currentDate = Instant.now();

            if (ChronoUnit.HOURS.between(lastExtractDateTime, currentDate) < extractInterval) {
                status = false;
            }
        }
        return status;
    }

    private List<ProductHierarchyNode> getProductHierarchyNodes() {
        final List<ProductHierarchyNode> productHierarchyNodes = productHierarchyRepository.findAll();
        return productHierarchyNodes;
    }

    @Override
    public DataExtractStatus getDataExtractStatus() {
        return dataExtractStatusRepository.findByExtractName(Constant.EXTRACT_NAME);
    }

    private void setExtractionStatus(final ExtractStatus status) {
        if (status.equals(STARTED)) {
            DataExtractStatus dataExtractStatus = getDataExtractStatus();
            if (dataExtractStatus != null) {
                dataExtractStatus.setExtractStatus(status);
                dataExtractStatus.setExtractTime(Instant.now());
                dataExtractStatusRepository.save(dataExtractStatus);
            } else {
                dataExtractStatus = new DataExtractStatus(Constant.EXTRACT_NAME, Instant.now(), status);
                dataExtractStatusRepository.save(dataExtractStatus);
            }
        } else if (status.equals(COMPLETED)) {
            final DataExtractStatus extractStatus = getDataExtractStatus();
            extractStatus.setExtractStatus(status);
            extractStatus.setExtractTime(Instant.now());
            dataExtractStatusRepository.save(extractStatus);
        }
    }
}
