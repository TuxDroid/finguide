package org.lucente.finguide.engine.services;

import org.lucente.finguide.engine.dto.CategoriesResponse;
import org.springframework.stereotype.Service;

@Service
public class CategoriesService {

    public CategoriesResponse getCategories() {
        return new CategoriesResponse( new String[] { "CRYPTO", "ETF_EQUITY", "BOND_SINGLE", "ETF_BOND", "EQUITY" });
    }

}
