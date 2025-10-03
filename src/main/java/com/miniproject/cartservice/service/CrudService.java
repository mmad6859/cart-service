package com.miniproject.cartservice.service;


public interface CrudService <T, ID> {
    T getById(ID id);
    T create(ID id);
    void delete(ID id);
}
