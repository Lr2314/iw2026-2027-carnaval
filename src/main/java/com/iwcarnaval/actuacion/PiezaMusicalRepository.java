package com.iwcarnaval.actuacion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

/** Acceso a datos de {@link PiezaMusical}. */
public interface PiezaMusicalRepository extends JpaRepository<PiezaMusical, UUID> {

    List<PiezaMusical> findByTituloContainingIgnoreCaseOrderByTituloAsc(String titulo);

    List<PiezaMusical> findByAutorIdOrderByTituloAsc(UUID autorId);

    List<PiezaMusical> findByTienePremioTrueOrderByTituloAsc();

    /** Busca por título o por nombre/apellidos del autor (repertorio público). */
    @Query("""
            select p from PiezaMusical p left join p.autor a
            where lower(p.titulo) like lower(concat('%', :texto, '%'))
               or lower(a.nombre) like lower(concat('%', :texto, '%'))
               or lower(a.apellidos) like lower(concat('%', :texto, '%'))
            order by p.titulo""")
    List<PiezaMusical> buscar(String texto);
}
