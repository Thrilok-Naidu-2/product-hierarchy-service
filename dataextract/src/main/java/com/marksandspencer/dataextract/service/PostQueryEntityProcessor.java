package com.marksandspencer.dataextract.service;

import java.util.List;

public interface PostQueryEntityProcessor<T, V> {
    V process(List<T> entities);
}
