/**
 * Project: ProjectWebStorefront
 * Purpose Details: Generic Data Access Object contract (based on the class DAO examples). Each method is one
 *                  CRUD operation on a database table; ProductsDAO implements it for the PRODUCT table.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package entity;

import java.util.List;
import java.util.Optional;

public interface DAO<T> {

    /** Read: one row by primary key. Optional is empty when no row has that key. */
    Optional<T> get(int id);

    /** Read: every row in the table. */
    List<T> getAll();

    /** Create: inserts a new row and returns the primary key the database generated. */
    int insert(T t);

    /** Update: saves changes to an existing row. Returns true when a row was changed. */
    boolean update(T t);

    /** Delete: removes the row with this primary key. Returns true when a row was removed. */
    boolean delete(int id);

    /** Column names of the underlying table, in table order. */
    List<String> getColumnNames();
}
