package com.mycompany.petshop.dao;

import java.util.List;

/** Contrato comum das operações de CRUD. Cada DAO concreto implementa para a sua entidade. */
public interface CrudDAO<T> {

    void inserir(T objeto);

    void atualizar(T objeto);

    void excluir(int id);

    /** Retorna null quando não existe. */
    T buscarPorId(int id);

    List<T> listarTodos();
}
