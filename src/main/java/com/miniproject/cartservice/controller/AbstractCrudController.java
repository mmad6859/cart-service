package com.miniproject.cartservice.controller;

import com.miniproject.cartservice.service.CrudService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

public abstract class AbstractCrudController <T, ID>{

    protected abstract CrudService<T, ID> getService();

    @GetMapping("/{id}")
    public ResponseEntity<T> getById(@PathVariable ID id) {
        T dto = getService().getById(id);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<T> create(@PathVariable ID id) {
        T created = getService().create(id);
        return ResponseEntity.status(201).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable ID id) {
        getService().delete(id);
        return ResponseEntity.noContent().build();
    }

}
