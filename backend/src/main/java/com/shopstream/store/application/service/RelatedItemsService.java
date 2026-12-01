package com.shopstream.store.application.service;

import com.shopstream.store.application.port.RelatedItemsProvider;

public class RelatedItemsService {
    private final RelatedItemsProvider relatedItemsProvider;

    public RelatedItemsService(RelatedItemsProvider relatedItemsProvider) {
        this.relatedItemsProvider = relatedItemsProvider;
    }
}
