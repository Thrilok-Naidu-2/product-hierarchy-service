package com.marksandspencer.producthierarchy.cache;

import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static java.util.Collections.unmodifiableList;

@Component
public class ProductHierarchyCache implements ApplicationListener<ApplicationReadyEvent> {

    private final ProductHierarchyRepository productHierarchyRepository;

    private CopyOnWriteArrayList<ProductHierarchyNode> allNodes;

    @Autowired
    public ProductHierarchyCache(ProductHierarchyRepository productHierarchyRepository) {
        this.productHierarchyRepository = productHierarchyRepository;
    }

    public List<ProductHierarchyNode> getAllNodes() {
        if (allNodes == null) {
            refresh();
        }

        return unmodifiableList(allNodes);
    }

    public void refresh() {
        allNodes = new CopyOnWriteArrayList<>(productHierarchyRepository.findAll());
    }

    @Scheduled(cron = "00 00 01 * * *")
    public void scheduledRefresh() {
        refresh();
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        refresh();
    }
}
