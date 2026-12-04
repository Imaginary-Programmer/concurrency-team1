package ru.idp.lw5.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.idp.lw5.dto.BatchResponse;
import ru.idp.lw5.dto.CreateBatchRequest;
import ru.idp.lw5.service.WarehouseService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/batches")
public class BatchController {

    private final WarehouseService service;

    public BatchController(WarehouseService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BatchResponse create(@RequestBody CreateBatchRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    public BatchResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<BatchResponse> list(@RequestParam(required = false) String productName) {
        return service.listActive(productName);
    }

    @PostMapping("/{id}/sell")
    public BatchResponse sell(@PathVariable Long id, @RequestParam int quantity) {
        return service.sell(id, quantity);
    }

    @PostMapping("/expire-check")
    public Map<String, Integer> expireCheck() {
        return Map.of("expired", service.expireOutdated());
    }
}
