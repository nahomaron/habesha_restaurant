package com.habesha.web;

import com.habesha.branch.Branch;
import com.habesha.branch.BranchRepository;
import com.habesha.menu.MenuItem;
import com.habesha.menu.MenuRepository;
import com.habesha.pricing.PriceCalculator;
import com.habesha.pricing.PricedItem;
import com.habesha.pricing.Quote;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/v1/branches")
class OrderingController {
    record MenuResponse(String currency, List<MenuItem> items) {}

    private final BranchRepository branches;
    private final MenuRepository menu;

    OrderingController(BranchRepository branches, MenuRepository menu) {
        this.branches = branches;
        this.menu = menu;
    }

    @GetMapping
    List<Branch> branches() {
        return branches.findAll();
    }

    @GetMapping("/{branchId}/menu")
    MenuResponse menu(@PathVariable("branchId") UUID branchId,
                      @RequestParam(name = "fastingOnly", defaultValue = "false") boolean fastingOnly) {
        Branch branch = requireBranch(branchId);
        List<MenuItem> items = menu.findByBranch(branchId).stream()
                .filter(item -> !fastingOnly || item.fasting()).toList();
        return new MenuResponse(branch.currency(), items);
    }

    @PostMapping("/{branchId}/quotes")
    Quote quote(@PathVariable("branchId") UUID branchId, @Valid @RequestBody QuoteRequest request) {
        Branch branch = requireBranch(branchId);
        Map<UUID, PricedItem> items = menu.findByBranch(branchId).stream()
                .collect(Collectors.toMap(MenuItem::id, MenuItem::priced));
        return PriceCalculator.quote(branch.terms(), items, request.fulfilment(),
                request.lines().stream().map(QuoteRequest.Line::toBasketLine).toList());
    }

    private Branch requireBranch(UUID id) {
        return branches.find(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found"));
    }
}
